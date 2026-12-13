package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;

@ExtendWith(MockitoExtension.class)
class KeyMap_keySet_Test {

    /**
     * Verifies that {@link KeyMap#keySet()} returns all keys, correctly handling
     * nested maps and array‑style keys (e.g. {@code list[0].foo}).
     */
    @Test
    void keySetShouldReturnAllEffectiveKeys() {
        KeyMap<String> map = new KeyMap<>();
        // Build a small hierarchy similar to the one used in the original test suite
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        map.findOrAdd("list[0]").putRootValue("bar");
        map.findOrAdd("list[0].foo").putRootValue("bar");
        // Sanity checks for the hierarchy
        assertEquals("bar", map.findRootValue("list[0].foo"));
        assertEquals("bar", map.findRootValue("list[0]"));
        // The method under test
        Set<String> keys = map.keySet();
        // Expected keys (the algorithm flattens the hierarchy)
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
        // Create a parent key and a child key that starts with '['
        map.findOrAdd("parent").findOrAdd("[child]").putRootValue("value");
        // The expected flattened key is "parent[child]" (no dot between them)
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
        // parent key ends with '[' -> we create "list[" then child "0"
        map.findOrAdd("list[").findOrAdd("0").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list[0"), keys);
    }

    @Test
    void keySet_ChildKeyStartsWithBracket_ShouldConcatenateWithoutDot() {
        KeyMap<String> map = new KeyMap<>();
        // parent "list", child "[0"
        map.findOrAdd("list").findOrAdd("[0]").putRootValue("v");
        Set<String> keys = map.keySet();
        assertEquals(Set.of("list[0"), keys);
    }

    @Test
    void keySet_ChildKeyStartsWithBracketClose_ShouldConcatenateWithoutDot() {
        KeyMap<String> map = new KeyMap<>();
        // parent "list", child "]"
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
        // The empty parent key yields an empty string, and concatenation produces ".child"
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
        // parent "p" has child "c" (no root value) which has child "d" with a root value
        map.findOrAdd("p").findOrAdd("c").findOrAdd("d").putRootValue("v");
        Set<String> keys = map.keySet();
        // Only the deepest key should appear because "c" lacks a root value
        assertEquals(Set.of("p.c.d"), keys);
    }

    @Test
    void keySet_ComplexMixedStructure() {
        KeyMap<String> map = new KeyMap<>();
        // alpha with root value
        map.findOrAdd("alpha").putRootValue("v");
        // beta with mixed children
        map.findOrAdd("beta").putRootValue("vBeta");
        map.findOrAdd("beta").findOrAdd("gamma").putRootValue("vGamma");
        map.findOrAdd("beta").findOrAdd("[0]").putRootValue("v0");
        map.findOrAdd("beta").findOrAdd("[1]").putRootValue("v1");
        map.findOrAdd("beta").findOrAdd("[1]").findOrAdd("inner").putRootValue("innerV");
        // delta[ with child extra
        map.findOrAdd("delta[").findOrAdd("extra").putRootValue("ex");
        Set<String> keys = map.keySet();
        Set<String> expected = Set.of("alpha", "beta.gamma", "beta[0", "beta[1.inner", "beta[1", "delta[", "delta[.extra");
        assertEquals(expected, keys);
    }

    @Test
    void keySet_NullKey_ThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        // Directly insert a null key into the underlying HashMap
        map.put(null, new KeyMap<>());
        assertThrows(NullPointerException.class, map::keySet, "Iterating over a map containing a null key should throw NullPointerException");
    }

    @Test
    void keySet_SelfReference_ThrowsStackOverflowError() {
        KeyMap<String> map = new KeyMap<>();
        // Create a self‑reference by putting the map into itself under some key
        map.put("self", map);
        assertThrows(StackOverflowError.class, map::keySet, "A self‑referencing child map should cause StackOverflowError");
    }

    @Test
    void keySet_NullChildKey_ThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd("parent");
        // Insert a null key inside the child map
        child.put(null, new KeyMap<>());
        assertThrows(NullPointerException.class, map::keySet, "A null child key should cause NullPointerException during traversal");
    }
}
