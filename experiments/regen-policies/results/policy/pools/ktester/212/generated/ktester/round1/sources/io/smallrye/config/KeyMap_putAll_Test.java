package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not strictly required but kept from template
@ExtendWith(MockitoExtension.class)
class KeyMap_putAll_Test {

    /* --------------------------------------------------------------------- */
    @Test
    void putAll_simpleMerge() {
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("root.foo").putRootValue("foo1");
        target.findOrAdd("root.bar").putRootValue("bar1");
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("root.baz").putRootValue("baz2");
        // same key, should be overwritten by target's existing node
        source.findOrAdd("root.foo").putRootValue("foo2");
        target.putAll(source);
        // existing entries stay unchanged
        assertEquals("foo1", target.findRootValue("root.foo"));
        assertEquals("bar1", target.findRootValue("root.bar"));
        // new entry from source is added
        assertEquals("baz2", target.findRootValue("root.baz"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void putAll_recursiveMerge() {
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("root").findOrAdd("foo").putRootValue("foo1");
        target.findOrAdd("root").findOrAdd("common").putRootValue("targetCommon");
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("root").findOrAdd("bar").putRootValue("bar2");
        source.findOrAdd("root").findOrAdd("common").putRootValue("sourceCommon");
        target.putAll(source);
        // values that existed only in target stay
        assertEquals("foo1", target.findRootValue("root.foo"));
        // values that existed only in source are added
        assertEquals("bar2", target.findRootValue("root.bar"));
        // when the same node exists in both maps, the original target node is kept
        // (the merge recurses into that node, but the root value of the node is not overwritten)
        assertEquals("targetCommon", target.findRootValue("root.common"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void putAll_anyNodeMerge() {
        // ---- target map ---------------------------------------------------
        KeyMap<String> target = new KeyMap<>();
        // regular entry
        target.findOrAdd("root.foo").putRootValue("fooTarget");
        // any‑node with its own root value and a child
        target.getOrCreateAny().putRootValue("anyTargetRoot");
        target.getAny().findOrAdd("wild").putRootValue("wildTarget");
        // ---- source map ---------------------------------------------------
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("root.bar").putRootValue("barSource");
        // any‑node with a different root value and another child
        source.getOrCreateAny().putRootValue("anySourceRoot");
        source.getAny().findOrAdd("extra").putRootValue("extraSource");
        // ---- merge ---------------------------------------------------------
        target.putAll(source);
        // regular entries are merged
        assertEquals("fooTarget", target.findRootValue("root.foo"));
        assertEquals("barSource", target.findRootValue("root.bar"));
        // the any‑node of the target is retained (its root value stays unchanged)
        assertEquals("anyTargetRoot", target.getAny().getRootValue());
        // children of the any‑node are merged
        assertEquals("wildTarget", target.getAny().findRootValue("wild"));
        assertEquals("extraSource", target.getAny().findRootValue("extra"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void putAll_sourceWithoutAnyLeavesTargetAnyIntact() {
        KeyMap<String> target = new KeyMap<>();
        target.getOrCreateAny().putRootValue("onlyTargetAny");
        target.getAny().findOrAdd("only").putRootValue("onlyTarget");
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("root.x").putRootValue("x");
        target.putAll(source);
        // regular entry from source is added
        assertEquals("x", target.findRootValue("root.x"));
        // any‑node from target is unchanged
        assertEquals("onlyTargetAny", target.getAny().getRootValue());
        assertEquals("onlyTarget", target.getAny().findRootValue("only"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllWithEmptySource() {
        KeyMap<Integer> destination = new KeyMap<>();
        // destination is empty, any == null
        // empty source
        destination.putAll(new KeyMap<>());
        assertTrue(destination.isEmpty());
        // any remains null
        assertNull(destination.getAny());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllAddsNewTopLevelEntry() {
        // destination is empty
        KeyMap<Integer> destination = new KeyMap<>();
        // source contains a top‑level key "foo" whose sub‑map has a root value 42
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("foo").putRootValue(42);
        destination.putAll(source);
        // destination now contains the new entry
        assertNotNull(destination.get("foo"));
        assertEquals(42, destination.findRootValue("foo"));
        // the sub‑map should have no children
        assertTrue(destination.get("foo").isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllMergesOverlappingTopLevelEntry() {
        // destination with a -> b (rootValue=1)
        KeyMap<Integer> destination = new KeyMap<>();
        destination.findOrAdd("a").findOrAdd("b").putRootValue(1);
        // source with a -> c (rootValue=2)
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("a").findOrAdd("c").putRootValue(2);
        destination.putAll(source);
        // original child "b" stays
        assertEquals(1, destination.findRootValue("a.b"));
        // new child "c" is added
        assertEquals(2, destination.findRootValue("a.c"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllCreatesAnyWhenDestinationAnyIsNull() {
        // destination any == null
        KeyMap<Integer> destination = new KeyMap<>();
        // source any with rootValue 99 and child "x" (rootValue=5)
        KeyMap<Integer> source = new KeyMap<>();
        source.getOrCreateAny().putRootValue(99);
        source.getAny().findOrAdd("x").putRootValue(5);
        destination.putAll(source);
        // any node should now exist in destination
        assertNotNull(destination.getAny());
        assertEquals(99, destination.getAny().getRootValue());
        assertEquals(5, destination.getAny().findRootValue("x"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllMergesAnyWhenBothAnyExist() {
        // destination any with rootValue 10 and child "z" (rootValue=3)
        KeyMap<Integer> destination = new KeyMap<>();
        destination.getOrCreateAny().putRootValue(10);
        destination.getAny().findOrAdd("z").putRootValue(3);
        // source any with rootValue 20 and child "y" (rootValue=7)
        KeyMap<Integer> source = new KeyMap<>();
        source.getOrCreateAny().putRootValue(20);
        source.getAny().findOrAdd("y").putRootValue(7);
        destination.putAll(source);
        // destination root value must stay 10
        assertEquals(10, destination.getAny().getRootValue());
        // existing child stays
        assertEquals(3, destination.getAny().findRootValue("z"));
        // new child from source is added
        assertEquals(7, destination.getAny().findRootValue("y"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllIgnoresAnyWhenSourceAnyIsNull() {
        // destination any with some data
        KeyMap<Integer> destination = new KeyMap<>();
        destination.getOrCreateAny().putRootValue(11);
        destination.getAny().findOrAdd("keep").putRootValue(4);
        // source without any (default)
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("regular").putRootValue(99);
        destination.putAll(source);
        // regular entry added
        assertEquals(99, destination.findRootValue("regular"));
        // any node unchanged
        assertEquals(11, destination.getAny().getRootValue());
        assertEquals(4, destination.getAny().findRootValue("keep"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllDeepRecursiveMerge() {
        // destination already has a -> e (rootValue=5)
        KeyMap<Integer> destination = new KeyMap<>();
        destination.findOrAdd("a").findOrAdd("e").putRootValue(5);
        // source: a -> b -> c (rootValue=30) and a -> d (rootValue=40)
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue(30);
        source.findOrAdd("a").findOrAdd("d").putRootValue(40);
        destination.putAll(source);
        // existing child stays
        assertEquals(5, destination.findRootValue("a.e"));
        // new branches added
        assertEquals(30, destination.findRootValue("a.b.c"));
        assertEquals(40, destination.findRootValue("a.d"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAllNullArgument() {
        KeyMap<Integer> destination = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> destination.putAll(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @Disabled("Demonstrates StackOverflowError – kept disabled to avoid test suite crash")
    void testPutAllSelfReferentialCycle() {
        KeyMap<Integer> source = new KeyMap<>();
        // create a self‑reference: map.put("self", map)
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<Integer>> raw = (Map<String, KeyMap<Integer>>) (Map<?, ?>) source;
        raw.put("self", source);
        KeyMap<Integer> destination = new KeyMap<>();
        // The following call will recurse indefinitely; we assert that it throws
        assertThrows(StackOverflowError.class, () -> destination.putAll(source));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @Disabled("Demonstrates StackOverflowError – kept disabled to avoid test suite crash")
    void testPutAllAnySelfReferentialCycle() {
        KeyMap<Integer> source = new KeyMap<>();
        // make source.any refer to source itself
        // any == source
        source.putAny(source);
        KeyMap<Integer> destination = new KeyMap<>();
        assertThrows(StackOverflowError.class, () -> destination.putAll(source));
    }
}