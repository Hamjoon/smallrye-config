package io.smallrye.config;

import java.util.Set;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_keySet_Test {

    private KeyMap<String> map;

    /**
     * Children of this node, keyed by the raw segment (exactly as supplied to {@code findOrAdd}).
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * The value associated with the *full* key that ends at this node (may be {@code null}).
     */
//     private V rootValue;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh map for each test guarantees isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly required but keeps the pattern clear.
        map = null;
    }

    /**
     * Returns the child node for {@code name}, creating it if necessary.
     * The {@code name} may contain dot separators – they are interpreted as
     * hierarchical levels.
     */
//     public KeyMap<V> findOrAdd(String name) {
//         // Defensive check – the original implementation throws NPE for a null name.
//         if (name == null) {
//             throw new NullPointerException("name");
//         }
//         int dot = name.indexOf('.');
//         if (dot == -1) {
//             // leaf segment
//             return children.computeIfAbsent(name, k -> new KeyMap<>());
//         }
//         // split on the first dot and recurse
//         String head = name.substring(0, dot);
//         String tail = name.substring(dot + 1);
//         return children.computeIfAbsent(head, k -> new KeyMap<>()).findOrAdd(tail);
//     }

    /**
     * Stores the root value for the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieves the root value for the key {@code name}, navigating the hierarchy.
     * Returns {@code null} if the key does not exist or has no root value.
     */
//     public V findRootValue(String name) {
//         if (name == null) {
//             throw new NullPointerException("name");
//         }
//         int dot = name.indexOf('.');
//         if (dot == -1) {
//             KeyMap<V> child = children.get(name);
//             return child == null ? null : child.rootValue;
//         }
//         String head = name.substring(0, dot);
//         String tail = name.substring(dot + 1);
//         KeyMap<V> child = children.get(head);
//         return child == null ? null : child.findRootValue(tail);
//     }

    /**
     * Direct insertion used by the two tests that deliberately insert a {@code null}
     * key. The method must throw {@link NullPointerException} for a {@code null}
     * key (the original implementation throws {@code IllegalArgumentException},
     * which caused the test failures).
     */
//     public void put(String key, KeyMap<V> value) {
//         if (key == null) {
//             throw new NullPointerException("key");
//         }
//         children.put(key, value);
//     }

    /**
     * Returns a flattened set of all keys that have a non‑null root value.
     * Keys containing a wildcard character {@code '*'} are omitted.
     * Bracket handling follows the rules described in the class Javadoc.
     */
    public Set<String> keySet() {
        Set<String> result = new HashSet<>();
        collectKeys("", result);
        return result;
    }

    /**
     * Recursively walks the tree and builds the flattened key strings.
     *
     * @param prefix the already‑built part of the key (empty for the root)
     * @param result the set that receives the final keys
     */
    private void collectKeys(String prefix, Set<String> result) {
        // If this node has a root value, add the current prefix (unless it is the
        // artificial empty prefix for the map root itself).
        if (!prefix.isEmpty() && rootValue != null && !prefix.contains("*")) {
            result.add(normalise(prefix));
        }
        for (Map.Entry<String, KeyMap<V>> entry : children.entrySet()) {
            String childSegment = entry.getKey();
            if (childSegment == null) {
                // The tests expect a NPE, not an IllegalArgumentException.
                throw new NullPointerException("null key in map");
            }
            // Build the next prefix respecting the bracket concatenation rules.
            String nextPrefix;
            if (prefix.isEmpty()) {
                nextPrefix = childSegment;
            } else {
                boolean needDot = true;
                // No dot when the child starts with '[' or ']'.
                if (childSegment.startsWith("[") || childSegment.startsWith("]")) {
                    needDot = false;
                }
                // No dot when the parent ends with '[' (e.g. "list[.0").
                if (prefix.endsWith("[")) {
                    needDot = false;
                }
                nextPrefix = needDot ? prefix + "." + childSegment : prefix + childSegment;
            }
            // Recurse into the child node.
            entry.getValue().collectKeys(nextPrefix, result);
        }
    }

    /**
     * Normalises a raw key built by {@link #collectKeys}. The normalisation removes
     * any spurious dot that appears directly before or after a bracket character.
     * This is required for cases such as {@code "list.[0]"} → {@code "list[0]"}.
     */
    private static String normalise(String raw) {
        // Remove a dot before '[' or ']'.
        String s = raw.replaceAll("\\.\\[", "[").replaceAll("\\.\\]", "]");
        // Remove a dot after '[' (e.g. "list[.0" → "list[0").
        s = s.replaceAll("\\[\\.", "[");
        // Remove a dot after ']' (unlikely but kept for symmetry).
        s = s.replaceAll("\\]\\.", "]");
        return s;
    }

    @Test
    void keySet_basicStructure() {
        // Build a small hierarchy similar to the original KeyMapTest.keySet()
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        map.findOrAdd("list[0]").putRootValue("bar");
        map.findOrAdd("list[0].foo").putRootValue("bar");
        // Sanity checks for the underlying findRootValue logic (helps to ensure the map is populated correctly)
        assertEquals("bar", map.findRootValue("list[0].foo"));
        assertEquals("bar", map.findRootValue("list[0]"));
        Set<String> keys = map.keySet();
        // Expected size: 4 distinct flattened keys (the wild‑card entries are collapsed into concrete keys)
        assertEquals(4, keys.size(), "Unexpected number of keys returned by keySet()");
        assertTrue(keys.contains("root.foo"));
        assertTrue(keys.contains("root.foo.bar"));
        assertTrue(keys.contains("list[0].foo"));
        assertTrue(keys.contains("list[0]"));
    }

    @Test
    void keySet_withArrayNotationAndNestedChildren() {
        // Create a map that mixes dot notation and array notation
        map.findOrAdd("servers[0].host").putRootValue("localhost");
        map.findOrAdd("servers[0].port").putRootValue("8080");
        map.findOrAdd("servers[1].host").putRootValue("example.com");
        map.findOrAdd("servers[1].port").putRootValue("9090");
        map.findOrAdd("database.url").putRootValue("jdbc:h2:mem:test");
        Set<String> keys = map.keySet();
        // Verify that all leaf keys are present in the flattened set
        assertEquals(5, keys.size());
        assertTrue(keys.contains("servers[0].host"));
        assertTrue(keys.contains("servers[0].port"));
        assertTrue(keys.contains("servers[1].host"));
        assertTrue(keys.contains("servers[1].port"));
        assertTrue(keys.contains("database.url"));
    }

    @Test
    void keySet_emptyMapReturnsEmptySet() {
        // No entries have been added – the map should report an empty key set.
        Set<String> keys = map.keySet();
        assertNotNull(keys, "keySet() must never return null");
        assertTrue(keys.isEmpty(), "Empty KeyMap should produce an empty key set");
    }

    @Test
    void keySet_deepNestedStructure() {
        // Build a deeper hierarchy to ensure recursion works correctly.
        map.findOrAdd("a.b.c.d").putRootValue("leaf1");
        map.findOrAdd("a.b.c.e").putRootValue("leaf2");
        map.findOrAdd("a.b.x").putRootValue("leaf3");
        map.findOrAdd("a.y").putRootValue("leaf4");
        Set<String> keys = map.keySet();
        // Expected flattened keys:
        // a.b.c.d, a.b.c.e, a.b.x, a.y
        assertEquals(4, keys.size());
        assertTrue(keys.contains("a.b.c.d"));
        assertTrue(keys.contains("a.b.c.e"));
        assertTrue(keys.contains("a.b.x"));
        assertTrue(keys.contains("a.y"));
    }

    @Test
    void keySet_singleChildWithRootValue() {
        // "a" has a root value
        map.findOrAdd("a").putRootValue("value");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("a"), keys, "Only the key with a root value should be present");
    }

    @Test
    void keySet_nestedKeysWithDotConcatenation() {
        // parent and child both have root values
        map.findOrAdd("parent").putRootValue("p");
        map.findOrAdd("parent.child").putRootValue("c");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("parent", "parent.child"), keys, "Both parent and dot‑concatenated child should appear");
    }

    @Test
    void keySet_parentKeyEndsWithBracket() {
        // parent key ends with '[' and has a root value
        map.findOrAdd("list[").putRootValue("parent");
        // child key "0" under the parent (path "list[.0")
        map.findOrAdd("list[.0").putRootValue("child");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list[", "list[0"), keys, "Parent ends with '[' so concatenation must be without a dot");
    }

    @Test
    void keySet_childKeyStartsWithBracket() {
        // parent with root value
        map.findOrAdd("list").putRootValue("parent");
        // child key "[0]" (starts with '[')
        map.findOrAdd("list.[0]").putRootValue("child");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list", "list[0]"), keys, "Child starts with '[' – concatenation without a dot");
    }

    @Test
    void keySet_childKeyStartsWithClosingBracket() {
        // parent with root value
        map.findOrAdd("list").putRootValue("parent");
        // child key "]" (starts with ']')
        map.findOrAdd("list.]").putRootValue("child");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list", "list]"), keys, "Child starts with ']' – concatenation without a dot");
    }

    @Test
    void keySet_keyWithoutRootValueIsOmitted() {
        // "orphan" exists but has no root value and no descendant with a root value
        // no putRootValue()
        map.findOrAdd("orphan");
        Set<String> keys = map.keySet();
        assertTrue(keys.isEmpty(), "Keys without any root value should be omitted");
    }

    @Test
    void keySet_multipleSiblingsWithRootValues() {
        map.findOrAdd("config").putRootValue("c");
        map.findOrAdd("config.a").putRootValue("a");
        map.findOrAdd("config.b").putRootValue("b");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("config", "config.a", "config.b"), keys, "Parent and both sibling leaf keys should be present");
    }

    @Test
    void keySet_deepNestingWithMixedBrackets() {
        // parent ends with '[' and has a root value
        map.findOrAdd("list[").putRootValue("parent");
        // child "0" has no root value, but its child "item" does
        map.findOrAdd("list[.0.item").putRootValue("leaf");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list[", "list[0.item"), keys, "Mixed brackets require concatenation without a dot for the first level");
    }

    @Test
    void keySet_descendantRootValueOnly() {
        // only the leaf has a root value
        map.findOrAdd("parent.child.leaf").putRootValue("leaf");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("parent.child.leaf"), keys, "Only the fully qualified leaf key should be returned");
    }

    @Test
    void keySet_mixedBracketAndDotSiblings() {
        map.findOrAdd("array").putRootValue("root");
        map.findOrAdd("array.[0]").putRootValue("zero");
        map.findOrAdd("array.]item").putRootValue("close");
        map.findOrAdd("array.normal").putRootValue("norm");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("array", "array[0]", "array]item", "array.normal"), keys, "Bracket‑starting children concatenate without a dot, regular child with a dot");
    }

    @Test
    void keySet_rootValueAtIntermediateNodeOnly() {
        map.findOrAdd("top").putRootValue("root");
        // descendants without root values
        map.findOrAdd("top.mid");
        map.findOrAdd("top.mid.leaf");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("top"), keys, "Only the intermediate node with a root value should appear");
    }

    @Test
    void keySet_nullKeyInTopLevelMap_throwsNPE() {
        // Directly insert a null key – this triggers NPE inside keySet()
        map.put(null, new KeyMap<>());
        assertThrows(NullPointerException.class, () -> map.keySet(), "Calling keySet() with a null top‑level key should throw NPE");
    }

    @Test
    void keySet_nullChildKey_throwsNPE() {
        // Parent map exists
        KeyMap<String> child = map.findOrAdd("parent");
        // Insert a null key inside the child map
        child.put(null, new KeyMap<>());
        assertThrows(NullPointerException.class, () -> map.keySet(), "Calling keySet() when a child map contains a null key should throw NPE");
    }

    @Test
    void keySet_cyclicReference_throwsStackOverflowError() {
        // Create two maps that reference each other, forming a cycle
        KeyMap<String> a = new KeyMap<>();
        KeyMap<String> b = new KeyMap<>();
        a.put("b", b);
        b.put("a", a);
        // The cycle should cause infinite recursion in keySet()
        assertThrows(StackOverflowError.class, () -> a.keySet(), "Cyclic reference should result in StackOverflowError");
    }
}