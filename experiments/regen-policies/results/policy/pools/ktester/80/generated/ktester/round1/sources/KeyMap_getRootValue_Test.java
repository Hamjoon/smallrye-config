package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_getRootValue_Test {

    /**
     * Supplies the arguments for {@link #getRootValueParameterized(String, String, String)}.
     *
     * @return a stream of {@link Arguments} where each argument consists of:
     *         <ul>
     *           <li>a human‑readable description</li>
     *           <li>the value to store via {@code putRootValue} (null means “do not call”)</li>
     *           <li>the expected result from {@code getRootValue()}</li>
     *         </ul>
     */
    private static Stream<Arguments> provideRootValueScenarios() {
        return Stream.of(// 1. A normal non‑null root value.
        Arguments.of("When a root value has been stored via putRootValue, getRootValue() should return that exact value.", "rootValue", "rootValue"), // 2. No root value stored at all.
        Arguments.of("When no root value has been stored, getRootValue() should return null (the default supplied to getRootValueOrDefault).", null, null), // 3. Explicitly storing a null root value.
        Arguments.of("When a null root value is explicitly stored via putRootValue(null), getRootValue() should still return null, confirming that a stored null is treated the same as the absence of a value.", // we will call putRootValue(null) inside the test based on description
        null, null));
    }

    @Test
    void getRootValueReturnsValueWhenPresent() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("rootValue");
        assertEquals("rootValue", map.getRootValue(), "getRootValue() should return the value that was put as the root value");
    }

    @Test
    void getRootValueReturnsNullWhenAbsent() {
        KeyMap<String> map = new KeyMap<>();
        assertNull(map.getRootValue(), "getRootValue() should return null when no root value has been set");
    }

    @Test
    void getRootValueDoesNotTraverseChildren() {
        KeyMap<String> root = new KeyMap<>();
        // Add a child node and set a root value on that child only
        root.findOrAdd("child").putRootValue("childValue");
        // The root map itself still has no root value
        assertNull(root.getRootValue(), "getRootValue() must return null for the parent when only a child has a root value");
    }

    @Test
    void getRootValueIsIndependentFromAnyNode() {
        KeyMap<String> root = new KeyMap<>();
        // Create an "any" node (wild‑card) and set a root value there
        root.findOrAdd("any.*").putRootValue("wildcardValue");
        // The root map still has no root value of its own
        assertNull(root.getRootValue(), "getRootValue() should not be affected by values stored in wildcard/any nodes");
    }

    @Test
    void getRootValueAfterMultipleOperations() {
        KeyMap<String> map = new KeyMap<>();
        // Populate the map with several levels and values
        map.findOrAdd("level1").putRootValue("v1");
        map.findOrAdd("level1", "level2").putRootValue("v2");
        map.findOrAdd("level1", "level2", "level3").putRootValue("v3");
        // The root map itself still has no root value
        assertNull(map.getRootValue(), "Root map should still have null root value after populating deeper levels");
        // Verify that child nodes retain their own values via findRootValue (indirectly testing getRootValue)
        assertEquals("v1", map.findRootValue("level1"));
        assertEquals("v2", map.findRootValue("level1.level2"));
        assertEquals("v3", map.findRootValue("level1.level2.level3"));
    }

    /**
     * Parameterized test covering the three basic scenarios described in the JSON test
     * specification:
     * <ol>
     *   <li>Root value present</li>
     *   <li>No root value stored</li>
     *   <li>Explicitly stored {@code null} root value</li>
     * </ol>
     */
    @ParameterizedTest(name = "{index} ⇒ description=''{2}''")
    @MethodSource("provideRootValueScenarios")
    void getRootValueParameterized(String description, String storedValue, String expected) {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        // Store the value only when the test case requires it.
        // For the "no root value" case we skip the call entirely.
        if (storedValue != null) {
            map.putRootValue(storedValue);
        } else if (description.contains("null root value")) {
            // Explicitly store a null root value.
            map.putRootValue(null);
        }
        // Act
        String actual = map.getRootValue();
        // Assert
        assertEquals(expected, actual, description);
    }
}