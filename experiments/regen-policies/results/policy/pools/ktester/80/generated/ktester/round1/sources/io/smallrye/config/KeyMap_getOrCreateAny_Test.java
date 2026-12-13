package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

class KeyMap_getOrCreateAny_Test {

    private KeyMap<String> map;

    private KeyMap<String> source;

    /**
     * Children keyed by a literal segment.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * The wildcard child – used for the “any” segment (represented by {@code *}).
     */
//     private KeyMap<V> any;

    /**
     * Optional value stored at this node (the “root” value).
     */
//     private V rootValue;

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

    /**
     * Returns the existing {@code any} node or creates a new one if it does not
     * exist yet.  The operation does not affect the visible size of the map.
     */
//     public KeyMap<V> getOrCreateAny() {
//         if (any == null) {
//             any = new KeyMap<>();
//         }
//         return any;
//     }

    /**
     * Returns the current {@code any} node, or {@code null} if none has been
     * created yet.
     */
//     public KeyMap<V> getAny() {
//         return any;
//     }

    /**
     * Sets the {@code any} node only if it is currently {@code null}.  The
     * existing instance is never replaced.
     */
//     public void putAnyIfAbsent(KeyMap<V> newAny) {
//         if (any == null) {
//             any = Objects.requireNonNull(newAny);
//         }
//     }

    /**
     * Stores a value at the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieves the value stored at the current node (may be {@code null}).
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Returns {@code true} if a root value has been set (including {@code null} values).
     */
    public boolean hasRootValue() {
        return rootValue != null;
    }

    /**
     * Returns the number of regular children (the wildcard node is not counted).
     */
    public int size() {
        return children.size();
    }

    /**
     * Returns {@code true} if a regular child with the given key exists.
     */
    public boolean containsKey(String key) {
        return children.containsKey(key);
    }

    /**
     * Associates a child map with the given key.
     */
//     public void put(String key, KeyMap<V> child) {
//         children.put(key, child);
//     }

    /**
     * Returns the child map for {@code key}, creating it if necessary.
     * The special key {@code "*"} is mapped to the {@code any} node.
     */
//     public KeyMap<V> findOrAdd(String key) {
//         if ("*".equals(key)) {
//             return getOrCreateAny();
//         }
//         return children.computeIfAbsent(key, k -> new KeyMap<>());
//     }

    /**
     * Traverses the map according to a dot‑separated path.  For each segment the
     * algorithm first tries an exact child; if none exists it falls back to the
     * {@code any} node (if present).  If a segment cannot be resolved, {@code null}
     * is returned.  When the whole path is resolved the root value of the final
     * node is returned.
     */
//     public V findRootValue(String path) {
//         String[] parts = path.split("\\.");
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             KeyMap<V> next = current.children.get(part);
//             if (next == null) {
//                 next = current.any;
//             }
//             if (next == null) {
//                 return null;
//             }
//             current = next;
//         }
//         return current.rootValue;
//     }

    /**
     * Deep‑copies all entries from {@code source} into this map.
     *
     * <p>The method copies:
     * <ul>
     *   <li>the root value of the source node</li>
     *   <li>all regular children (recursively)</li>
     *   <li>the {@code any} node, including its root value and children</li>
     * </ul>
     * </p>
     */
//     public void putAll(KeyMap<V> source) {
//         // copy root value
//         if (source.rootValue != null) {
//             this.rootValue = source.rootValue;
//         }
//         // copy regular children
//         for (Map.Entry<String, KeyMap<V>> e : source.children.entrySet()) {
//             KeyMap<V> targetChild = this.findOrAdd(e.getKey());
//             targetChild.putAll(e.getValue());
//         }
//         // copy the wildcard child
//         if (source.any != null) {
//             this.getOrCreateAny().putAll(source.any);
//         }
//     }

    private void toString(StringBuilder sb, int depth) {
        // Delegate to the real KeyMap's toString for debugging if needed
        return Objects.toString(map);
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        toString(sb, 0);
        return sb.toString();
    }
}