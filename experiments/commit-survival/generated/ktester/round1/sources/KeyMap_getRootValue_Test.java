package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_getRootValue_Test {

    /**
     * The map used in each test – created fresh for every test method.
     */
    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // A brand‑new, empty map for each test.
        root = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the map will be garbage‑collected.
        root = null;
    }

    private static Stream<Arguments> provideAbsenceScenarios() {
        // Currently only one scenario, but the stream can be expanded.
        return Stream.of(Arguments.of(new KeyMap<String>(), "A newly created KeyMap has no root value."));
    }

    @Test
    void getRootValueWhenValueIsSet() {
        root.putRootValue("rootValue");
        assertEquals("rootValue", root.getRootValue(), "getRootValue() should return the value that was put on the same node");
    }

    @Test
    void getRootValueWhenNoValueIsSet() {
        assertNull(root.getRootValue(), "getRootValue() should return null when no root value has been stored");
    }

    @Test
    void getRootValueOnNestedNode() {
        // Build a hierarchy: root -> a -> b
        root.findOrAdd("a").putRootValue("valueA");
        root.findOrAdd("a", "b").putRootValue("valueB");
        // Retrieve the node for "a"
        KeyMap<String> aNode = root.find("a");
        assertNotNull(aNode, "The node for key 'a' must exist");
        assertEquals("valueA", aNode.getRootValue(), "The nested node should return its own root value");
        // Retrieve the node for "a.b"
        KeyMap<String> bNode = root.find("a").find("b");
        assertNotNull(bNode, "The node for key 'a.b' must exist");
        assertEquals("valueB", bNode.getRootValue(), "The deeper nested node should return its own root value");
    }

    @Test
    void getRootValueDoesNotLeakFromChildren() {
        // Only the child node has a root value.
        root.findOrAdd("child").putRootValue("childValue");
        // The parent (root) must still have no root value.
        assertNull(root.getRootValue(), "A parent node should not see the root value of its children");
    }

    @Test
    void getRootValueOrDefaultReturnsDefaultWhenNull() {
        String defaultVal = "default";
        assertEquals(defaultVal, root.getRootValueOrDefault(defaultVal), "When no value is present, getRootValueOrDefault should return the supplied default");
    }

    @Test
    void getRootValueOrDefaultReturnsActualWhenPresent() {
        root.putRootValue("actual");
        assertEquals("actual", root.getRootValueOrDefault("default"), "When a value is present, getRootValueOrDefault should ignore the default");
    }

    @Test
    void rootValueOverwritten() {
        // First value
        root.putRootValue("alpha");
        // Overwrite with a second value
        root.putRootValue("beta");
        assertEquals("beta", root.getRootValue(), "After overwriting, getRootValue() must reflect the latest value");
    }

    @Test
    void rootValueRemoved() {
        root.putRootValue("toBeRemoved");
        // Remove the root entry
        root.removeRootValue();
        assertNull(root.getRootValue(), "After removal, getRootValue() should return null");
        assertFalse(root.hasRootValue(), "hasRootValue() must be false after removal");
    }

    @Test
    void isolationBetweenDifferentKeyMapInstances() {
        // First independent map
        KeyMap<String> first = new KeyMap<>();
        first.putRootValue("first");
        // Second independent map
        KeyMap<String> second = new KeyMap<>();
        second.putRootValue("second");
        assertEquals("first", first.getRootValue(), "First map should return its own root value");
        assertEquals("second", second.getRootValue(), "Second map should return its own root value");
        // Ensure no cross‑contamination
        assertNotEquals(first.getRootValue(), second.getRootValue(), "Values of distinct maps must not interfere with each other");
    }

    @Test
    void rootValueWithNullStoredExplicitly() {
        // Store a null value explicitly
        root.putRootValue(null);
        // The value is null, but the entry exists
        assertNull(root.getRootValue(), "Explicitly stored null should be returned as null");
        assertTrue(root.hasRootValue(), "hasRootValue() must be true when a null value is stored");
    }

    @Test
    void rootValueAfterClearOperation() {
        root.putRootValue("gamma");
        // clear() removes all entries, including the root entry
        root.clear();
        assertNull(root.getRootValue(), "After clear(), the root value must be removed");
        assertFalse(root.hasRootValue(), "hasRootValue() must be false after clear()");
    }

    @Test
    void rootValueInNestedKeyMapDoesNotAffectParent() {
        // Child node gets its own root value
        KeyMap<String> child = root.findOrAdd("child");
        child.putRootValue("delta");
        // Verify child's own value
        assertEquals("delta", child.getRootValue(), "Child node should return its own root value");
        // Parent (root) must still have no root value
        assertNull(root.getRootValue(), "Parent node should remain without a root value");
    }

    @Test
    void rootValueWithNonStringGenericType() {
        // Use an Integer generic type
        KeyMap<Integer> intMap = new KeyMap<>();
        intMap.putRootValue(42);
        assertEquals(42, intMap.getRootValue(), "KeyMap<Integer> must correctly store and return an Integer root value");
    }

    @Test
    void rootValueStabilityAcrossRepeatedCalls() {
        root.putRootValue("epsilon");
        // Call getRootValue() several times and ensure the result never changes
        for (int i = 0; i < 5; i++) {
            assertEquals("epsilon", root.getRootValue(), "Repeated calls must consistently return the same root value");
        }
    }

    @Test
    void rootValueAfterRemovalAndReaddition() {
        root.putRootValue("zeta");
        root.removeRootValue();
        // Re‑add a new value after removal
        root.putRootValue("eta");
        assertEquals("eta", root.getRootValue(), "After removal and re‑addition, the new value must be returned");
    }

    /**
     * Demonstrates a parameterised approach for the "Root value absence (default null)"
     * group, even though a single test already covers it. This method shows how to
     * extend the suite if more variants are added later.
     */
    @ParameterizedTest
    @MethodSource("provideAbsenceScenarios")
    void rootValueAbsenceScenarios(KeyMap<String> map, String description) {
        assertNull(map.getRootValue(), description);
    }
}