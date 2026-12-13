package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_5_Test {

    /* --------------------------------------------------------------------- */
    private static java.util.stream.IntStream IntStream = java.util.stream.IntStream.range(0, 0);

    @Test
    void findOrAddVarArgs_basicHierarchy() {
        KeyMap<String> map = new KeyMap<>();
        // Build a small hierarchy using the var‑args overload
        map.findOrAdd("root", "foo").putRootValue("bar");
        map.findOrAdd("root", "foo", "bar").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("anything");
        // Verify that look‑ups resolve correctly
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @Test
    void findOrAddVarArgs_reuseExistingNode() {
        KeyMap<String> map = new KeyMap<>();
        // First insertion
        map.findOrAdd("a", "b", "c").putRootValue("first");
        // Second call with the same path should return the same node (no new node created)
        KeyMap<String> sameNode = map.findOrAdd("a", "b", "c");
        sameNode.putRootValue("second");
        // The value should be overwritten by the second putRootValue call
        assertEquals("second", map.findRootValue("a.b.c"));
    }

    @Test
    void findOrAddVarArgs_withWildcardAndAny() {
        KeyMap<String> map = new KeyMap<>();
        // Create a wildcard node and then attach an "any" node to it
        KeyMap<String> wildcard = map.findOrAdd("map", "key", "*");
        wildcard.putRootValue("wildValue");
        // exercise putAny
        wildcard.putAny(map.findOrAdd("map", "key", "*"));
        // All concrete keys under the wildcard should resolve to the same value
        assertEquals("wildValue", map.findRootValue("map.key.one"));
        assertEquals("wildValue", map.findRootValue("map.key.one[1]"));
        assertEquals("wildValue", map.findRootValue("map.key.one.two"));
        assertEquals("wildValue", map.findRootValue("map.key.one.two.three"));
    }

    @Test
    void findOrAddVarArgs_emptySegmentIsIgnored() {
        KeyMap<String> map = new KeyMap<>();
        // The path contains an empty segment after the trailing dot
        map.findOrAdd("root", "foo", "*").putRootValue("bar");
        // Normal resolution works
        assertEquals("bar", map.findRootValue("root.foo.bar"));
        // An empty segment should not produce a value
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void findOrAddVarArgs_usingIterableAndStream() {
        KeyMap<String> map = new KeyMap<>();
        // Build using a List created from a Stream (covers the overload that accepts Iterable)
        map.findOrAdd(Stream.of("root", "foo").collect(Collectors.toList())).putRootValue("bar");
        map.findOrAdd(Stream.of("root", "foo", "bar").collect(Collectors.toList())).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*").collect(Collectors.toList())).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*", "baz").collect(Collectors.toList())).putRootValue("anything");
        // Assertions are identical to the var‑args test – they prove the same logic works
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    /**
     * 1. Basic validation – null array ***************************************
     */
    @Test
    void findOrAddVarArgs_nullArray_throwsNPE() {
        KeyMap<String> map = new KeyMap<>();
        // The var‑args overload forwards to findOrAdd(String[], int, int) which
        // is expected to reject a null array with a NullPointerException.
        assertThrows(NullPointerException.class, () -> map.findOrAdd((String[]) null));
    }

    /**
     * 2. Basic validation – empty array ***************************************
     */
    @Test
    void findOrAddVarArgs_emptyArray_returnsSelf() {
        KeyMap<String> map = new KeyMap<>();
        // The contract says an empty key list means “no navigation”, so the same
        // map instance must be returned.
        KeyMap<String> result = map.findOrAdd();
        assertSame(map, result, "Empty var‑args should return the invoking map instance");
    }

    /**
     * 3. Single key insertion *************************************************
     */
    @Test
    void findOrAddVarArgs_singleKey_createsChild() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd("alpha");
        assertNotNull(child, "Returned child map must not be null");
        // The child should be stored under the key "alpha"
        assertTrue(map.containsKey("alpha"), "Parent map must contain the key \"alpha\"");
        assertSame(child, map.get("alpha"), "Returned child must be the same instance stored in the parent");
    }

    /**
     * 4. Multi‑key insertion **************************************************
     */
    @Test
    void findOrAddVarArgs_multiKey_createsHierarchy() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> leaf = map.findOrAdd("level1", "level2", "level3");
        // Verify deepest node is returned
        assertNotNull(leaf, "Leaf node must not be null");
        // Verify the whole chain exists
        assertTrue(map.containsKey("level1"));
        KeyMap<String> lvl2 = map.get("level1");
        assertNotNull(lvl2);
        assertTrue(lvl2.containsKey("level2"));
        KeyMap<String> lvl3 = lvl2.get("level2");
        assertNotNull(lvl3);
        assertTrue(lvl3.containsKey("level3"));
        assertSame(leaf, lvl3.get("level3"));
    }

    /**
     * 5. Existing path reuse *************************************************
     */
    @Test
    void findOrAddVarArgs_existingPath_returnsSameInstance() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> first = map.findOrAdd("reuse", "path");
        KeyMap<String> second = map.findOrAdd("reuse", "path");
        // Both calls must return the exact same object (no new node created)
        assertSame(first, second, "Repeated findOrAdd on the same path should return the same leaf instance");
    }

    /**
     * 6. Null element inside array *******************************************
     */
    @Test
    void findOrAddVarArgs_nullElementInsideArray_throwsNPE() {
        KeyMap<String> map = new KeyMap<>();
        // One of the elements is null – the method should fail fast.
        assertThrows(NullPointerException.class, () -> map.findOrAdd("valid", null, "more"));
    }

    /**
     * 7. Empty string as a key **********************************************
     */
    @Test
    void findOrAddVarArgs_emptyStringKey_createsEntry() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd("");
        assertNotNull(child, "Child map for empty string must not be null");
        assertTrue(map.containsKey(""), "Parent map must contain the empty string key");
        assertSame(child, map.get(""), "Returned child must be the same instance stored under the empty key");
    }

    /**
     * 8. Large number of keys – stress test **********************************
     */
//     @Test
//     void findOrAddVarArgs_hundredKeys_buildsDeepHierarchy() {
//         KeyMap<String> map = new KeyMap<>();
//         // Build a 100‑level hierarchy: k0.k1....k99
//         List<String> keys = IntStream.rangeClosed(0, 99).mapToObj(i -> "k" + i).collect(Collectors.toList());
//         // Convert List<String> to var‑args array
//         KeyMap<String> leaf = map.findOrAdd(keys.toArray(new String[0]));
//         // Verify that the leaf is indeed the deepest node
//         assertNotNull(leaf, "Leaf node must not be null");
//         // Walk the hierarchy back to the root to ensure each level exists
//         KeyMap<String> cursor = map;
//         for (int i = 0; i < keys.size(); i++) {
//             String key = keys.get(i);
//             assertTrue(cursor.containsKey(key), "Missing key at depth " + i + ": " + key);
//             cursor = cursor.get(key);
//             assertNotNull(cursor, "Node at depth " + i + " should not be null");
//         }
//         // The cursor after the loop should be the same as the leaf returned earlier
//         assertSame(leaf, cursor, "The traversed leaf must be the same instance returned by findOrAdd");
//     }
}