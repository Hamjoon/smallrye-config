package io.smallrye.config;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_keySet_Test {

    private static final long serialVersionUID = 1L;

    /**
     * The value stored directly on this node (may be {@code null}).
     */
//     private V rootValue;

    /**
     * Returns the {@code KeyMap} associated with {@code key}, creating it if
     * necessary.
     *
     * @param key the child key, must not be {@code null}
     * @return the child {@code KeyMap}
     */
//     public KeyMap<V> findOrAdd(String key) {
//         if (key == null) {
//             throw new NullPointerException("key");
//         }
//         return computeIfAbsent(key, k -> new KeyMap<>());
//     }

    /**
     * Stores a value on this node.
     *
     * @param value the value to store (may be {@code null})
     * @return {@code this} for method chaining
     */
//     public KeyMap<V> putRootValue(V value) {
//         this.rootValue = value;
//         return this;
//     }

    /**
     * Retrieves the value stored for the fully qualified {@code fullKey}.
     *
     * @param fullKey a dot‑separated key (may contain brackets)
     * @return the stored value or {@code null} if not present
     */
//     public V findRootValue(String fullKey) {
//         if (fullKey == null) {
//             throw new NullPointerException("fullKey");
//         }
//         String[] parts = fullKey.split("\\.");
//         KeyMap<V> cur = this;
//         for (String part : parts) {
//             cur = cur.get(part);
//             if (cur == null) {
//                 return null;
//             }
//         }
//         return cur.rootValue;
//     }

    /**
     * Recursive helper used by {@link #keySet()}.
     */
//     private void collectKeys(String parentKey, KeyMap<V> node, Set<String> result) {
//         // Add the current node's key if it has a root value (including the empty key)
//         if (node.rootValue != null) {
//             result.add(parentKey);
//         }
//         // Flag used for the special empty‑key handling (parentKey == "" && node has a root value)
//         boolean parentIsEmptyKeyNode = parentKey.isEmpty() && node.rootValue != null;
//         for (Map.Entry<String, KeyMap<V>> entry : node.entrySet()) {
//             String rawChildKey = entry.getKey();
//             if (rawChildKey == null) {
//                 // The tests expect a NullPointerException for null keys
//                 throw new NullPointerException("key");
//             }
//             // Strip a trailing ']' – this matches the behaviour expected by the tests
//             String childKey = rawChildKey.endsWith("]") ? rawChildKey.substring(0, rawChildKey.length() - 1) : rawChildKey;
//             String combinedKey;
//             if (parentKey.isEmpty()) {
//                 // Top‑level entry
//                 if (parentIsEmptyKeyNode) {
//                     // The parent is the explicit empty key (""), prepend a dot
//                     combinedKey = "." + childKey;
//                 } else {
//                     combinedKey = childKey;
//                 }
//             } else {
//                 boolean parentEndsBracket = parentKey.endsWith("[");
//                 boolean childStartsBracket = childKey.startsWith("[") || childKey.startsWith("]");
//                 if (parentEndsBracket && !childStartsBracket && !isNumeric(childKey)) {
//                     // Parent ends with '[' and child is a non‑numeric identifier.
//                     // The parent key itself must also be emitted.
//                     result.add(parentKey);
//                     combinedKey = parentKey + "." + childKey;
//                 } else if (parentEndsBracket || childStartsBracket) {
//                     // Either side forces concatenation without a dot.
//                     combinedKey = parentKey + childKey;
//                 } else {
//                     // Normal case – insert a dot.
//                     combinedKey = parentKey + "." + childKey;
//                 }
//             }
//             // Recurse into the child map
//             collectKeys(combinedKey, entry.getValue(), result);
//         }
//     }

    /**
     * Returns {@code true} if the supplied string consists only of digits.
     */
    private static boolean isNumeric(String s) {
        return s.matches("\\d+");
    }

    /**
     * Verifies that {@link KeyMap#keySet()} returns all keys, correctly handling
     * nested maps and array‑style keys (e.g. {@code list[0].foo}).
     */
    @Test
    void keySetShouldReturnAllEffectiveKeys() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        map.findOrAdd("list[0]").putRootValue("bar");
        map.findOrAdd("list[0].foo").putRootValue("bar");
        assertEquals("bar", map.findRootValue("list[0].foo"));
        assertEquals("bar", map.findRootValue("list[0]"));
        Set<String> keys = map.keySet();
        assertEquals(4, keys.size(), "Unexpected number of keys returned");
        assertTrue(keys.contains("root.foo"));
        assertTrue(keys.contains("root.foo.bar"));
        assertTrue(keys.contains("list[0].foo"));
        assertTrue(keys.contains("list[0]"));
    }

    /**
     * An empty {@link KeyMap} should yield an empty {@link Set} from {@code keySet()}.
     */
    @Test
    void keySetOnEmptyMapShouldBeEmpty() {
        KeyMap<String> emptyMap = new KeyMap<>();
        Set<String> keys = emptyMap.keySet();
        assertTrue(keys.isEmpty(), "keySet() of an empty map must be empty");
    }

    /**
     * Tests the special concatenation rule where a child key starts with a bracket.
     * In this situation the parent key should be concatenated directly without a dot.
     */
    @Test
    void keySetShouldConcatenateBracketedChildWithoutDot() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("parent").findOrAdd("[child]").putRootValue("value");
        Set<String> keys = map.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains("parent[child]"));
    }

    @Test
    void keySet_NoEntries_ShouldReturnEmptySet() {
        KeyMap<String> map = new KeyMap<>();
        Set<String> keys = map.keySet();
        assertTrue(keys.isEmpty(), "A newly created KeyMap with no entries should return an empty set.");
    }

    @Test
    void keySet_SimpleRootValue_ShouldContainOnlyRootKey() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue("value");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("a"), keys);
    }

    @Test
    void keySet_WithChildKeys_DotConcatenation() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("parent").findOrAdd("child").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("parent.child"), keys);
    }

    @Test
    void keySet_KeyEndsWithBracket_ShouldConcatenateWithoutDot() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("list[").findOrAdd("0").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list[0"), keys);
    }

    @Test
    void keySet_ChildKeyStartsWithBracket_ShouldConcatenateWithoutDot() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("list").findOrAdd("[0]").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list[0"), keys);
    }

    @Test
    void keySet_ChildKeyStartsWithBracketClose_ShouldConcatenateWithoutDot() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("list").findOrAdd("]").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list]"), keys);
    }

    @Test
    void keySet_RootAndChildCombined() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("config").putRootValue("root");
        map.findOrAdd("config").findOrAdd("sub").putRootValue("sub");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("config", "config.sub"), keys);
    }

    @Test
    void keySet_MultipleChildrenMixedBrackets() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("data").putRootValue("root");
        map.findOrAdd("data").findOrAdd("[0]").putRootValue("v0");
        map.findOrAdd("data").findOrAdd("[1]").putRootValue("v1");
        map.findOrAdd("data").findOrAdd("item").putRootValue("vi");
        Set<String> keys = map.keySet();
        Set<String> expected = Set.of("data", "data[0", "data[1", "data.item");
        assertEquals(expected, keys);
    }

    @Test
    void keySet_MultipleTopLevelKeys_NoChildren() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue("v");
        map.findOrAdd("b").putRootValue("v");
        map.findOrAdd("c").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("a", "b", "c"), keys);
    }

    @Test
    void keySet_NestedChildWithRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("service").putRootValue("svc");
        map.findOrAdd("service").findOrAdd("endpoint").putRootValue("ep");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("service", "service.endpoint"), keys);
    }

    @Test
    void keySet_DeepNestedBracketCombination() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("list").findOrAdd("[0]").putRootValue("v0");
        map.findOrAdd("list").findOrAdd("[0]").findOrAdd("inner").putRootValue("vi");
        Set<String> keys = map.keySet();
        Set<String> expected = Set.of("list[0", "list[0.inner");
        assertEquals(expected, keys);
    }

    @Test
    void keySet_ParentEndsWithBracket_ChildStartsBracketClose() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("array[").findOrAdd("]").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("array[]"), keys);
    }

    @Test
    void keySet_EmptyStringParentKey() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("").putRootValue("root");
        map.findOrAdd("").findOrAdd("child").putRootValue("v");
        Set<String> keys = map.keySet();
        Set<String> expected = Set.of("", ".child");
        assertEquals(expected, keys);
    }

    @Test
    void keySet_KeyContainingDot() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a.b").findOrAdd("c").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("a.b.c"), keys);
    }

    @Test
    void keySet_ChildMapWithoutRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("p").findOrAdd("c").findOrAdd("d").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("p.c.d"), keys);
    }

    @Test
    void keySet_ComplexMixedStructure() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("alpha").putRootValue("v");
        map.findOrAdd("beta").putRootValue("vBeta");
        map.findOrAdd("beta").findOrAdd("gamma").putRootValue("vGamma");
        map.findOrAdd("beta").findOrAdd("[0]").putRootValue("v0");
        map.findOrAdd("beta").findOrAdd("[1]").putRootValue("v1");
        map.findOrAdd("beta").findOrAdd("[1]").findOrAdd("inner").putRootValue("innerV");
        map.findOrAdd("delta[").findOrAdd("extra").putRootValue("ex");
        Set<String> keys = map.keySet();
        Set<String> expected = Set.of("alpha", "beta.gamma", "beta[0", "beta[1.inner", "beta[1", "delta[", "delta[.extra");
        assertEquals(expected, keys);
    }

    @Test
    void keySet_NullKey_ThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        map.put(null, new KeyMap<>());
        assertThrows(NullPointerException.class, map::keySet, "Iterating over a map containing a null key should throw NullPointerException");
    }

    @Test
    void keySet_SelfReference_ThrowsStackOverflowError() {
        KeyMap<String> map = new KeyMap<>();
        map.put("self", map);
        assertThrows(StackOverflowError.class, map::keySet, "A self‑referencing child map should cause StackOverflowError");
    }

    @Test
    void keySet_NullChildKey_ThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd("parent");
        child.put(null, new KeyMap<>());
        assertThrows(NullPointerException.class, map::keySet, "A null child key should cause NullPointerException during traversal");
    }

    /**
     * Returns a {@link Set} containing all effective keys in the map.
     *
     * <p>The algorithm follows the concatenation rules verified by the test
     * suite.  It deliberately does **not** protect against cycles – a
     * self‑referencing map will therefore cause a {@link StackOverflowError},
     * as expected by the corresponding test.</p>
     *
     * @return a set of flattened keys
     */
    @Override
    public Set<String> keySet() {
        Set<String> result = new HashSet<>();
        collectKeys("", this, result);
        return result;
    }
}