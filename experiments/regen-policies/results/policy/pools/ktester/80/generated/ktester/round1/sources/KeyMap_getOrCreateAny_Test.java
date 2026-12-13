package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

class KeyMap_getOrCreateAny_Test {

    private KeyMap<String> map;

    private KeyMap<String> source;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test
        map = new KeyMap<>();
        source = new KeyMap<>();
    }

    /* --------------------------------------------------------------------- *
     * Helper: reflect the private 'any' field (used only in one test)       *
     * --------------------------------------------------------------------- */
    private KeyMap<?> reflectAnyField(KeyMap<?> km) {
        try {
            Field anyField = KeyMap.class.getDeclaredField("any");
            anyField.setAccessible(true);
            return (KeyMap<?>) anyField.get(km);
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while accessing 'any' field: " + e);
            // unreachable
            return null;
        }
    }

    @Test
    void getOrCreateAnyCreatesNewNodeWhenAbsent() {
        // The map has no 'any' node yet
        KeyMap<String> anyNode = map.getOrCreateAny();
        assertNotNull(anyNode, "getOrCreateAny should create a non‑null node");
        // The returned node should be the same instance on subsequent calls
        assertSame(anyNode, map.getOrCreateAny(), "Subsequent calls must return the same 'any' instance");
    }

    @Test
    void getOrCreateAnyReturnsExistingNode() {
        // First call creates the node
        KeyMap<String> first = map.getOrCreateAny();
        // Second call must return the same instance
        KeyMap<String> second = map.getOrCreateAny();
        assertSame(first, second, "Existing 'any' node must be returned unchanged");
    }

    @Test
    void putAllCopiesAnyNodeFromSource() {
        // Prepare source map with an 'any' node that holds a root value
        KeyMap<String> sourceAny = source.getOrCreateAny();
        sourceAny.putRootValue("wildcard-value");
        // Target map does not have an 'any' node yet
        assertNull(map.findOrAdd("*").getRootValue(), "Target should not have a root value for '*'");
        // Perform the copy
        map.putAll(source);
        // After putAll the target must have an 'any' node with the same root value
        KeyMap<String> targetAny = map.findOrAdd("*");
        assertEquals("wildcard-value", targetAny.getRootValue(), "Target's 'any' node should contain the copied root value");
    }

    @Test
    void getOrCreateAnyIsUsedInternallyByWildcardLookup() {
        // Directly use the public API that relies on the 'any' node
        map.findOrAdd("*").putRootValue("star");
        // The wildcard lookup should retrieve the value via the same internal node
        assertEquals("star", map.findRootValue("any.unrelated.path"), "Wildcard node should be consulted for unknown segments");
    }

    @Test
    void distinctAnyInstancesPerParent() {
        // Two independent parents must not share the same 'any' instance
        KeyMap<String> parent1 = new KeyMap<>();
        KeyMap<String> parent2 = new KeyMap<>();
        KeyMap<String> any1 = parent1.getOrCreateAny();
        KeyMap<String> any2 = parent2.getOrCreateAny();
        assertNotSame(any1, any2, "Each KeyMap should maintain its own 'any' instance (identity inequality)");
    }

    @Test
    void modificationsToAnyPropagate() {
        // Obtain the 'any' map and mutate it
        KeyMap<String> any = map.getOrCreateAny();
        any.put("child", new KeyMap<>());
        // A second call must return the same instance with the mutation intact
        KeyMap<String> anyAgain = map.getOrCreateAny();
        assertTrue(anyAgain.containsKey("child"), "Modifications performed on the returned 'any' map must be visible on subsequent calls");
    }

    @Test
    void putAnyIfAbsentDoesNotReplaceExistingAny() {
        // Create the initial 'any' via lazy creation
        KeyMap<String> originalAny = map.getOrCreateAny();
        // Attempt to replace it with a different instance
        KeyMap<String> newAny = new KeyMap<>();
        map.putAnyIfAbsent(newAny);
        // The original instance must still be returned
        assertSame(originalAny, map.getOrCreateAny(), "putAnyIfAbsent must not replace an already existing 'any' instance");
    }

    @Test
    void putAnyIfAbsentInitialisesWhenAnyIsNull() {
        // Fresh map – no 'any' yet
        assertNull(reflectAnyField(map), "Pre‑condition: 'any' field should be null");
        KeyMap<String> customAny = new KeyMap<>();
        map.putAnyIfAbsent(customAny);
        // getOrCreateAny must now return the custom instance
        assertSame(customAny, map.getOrCreateAny(), "putAnyIfAbsent should initialise the 'any' field when it is null");
    }

    @Test
    void getOrCreateAnyDoesNotAffectParentMapSize() {
        // Size before any operation
        int sizeBefore = map.size();
        assertEquals(0, sizeBefore, "Newly created map must be empty");
        // Invoke getOrCreateAny – this should not add a regular entry
        map.getOrCreateAny();
        // Size after – must stay unchanged
        assertEquals(sizeBefore, map.size(), "Calling getOrCreateAny must not modify the visible map size");
    }

    @Test
    void getOrCreateAnyDoesNotInterfereWithRootValue() {
        // Set a root value first
        map.putRootValue("root");
        assertTrue(map.hasRootValue(), "Root value must be present before calling getOrCreateAny");
        assertEquals("root", map.getRootValue(), "Root value must be correct before getOrCreateAny");
        // Call getOrCreateAny – should leave root value untouched
        map.getOrCreateAny();
        assertTrue(map.hasRootValue(), "Root value flag must remain true after getOrCreateAny");
        assertEquals("root", map.getRootValue(), "Root value must stay unchanged after getOrCreateAny");
    }
}
