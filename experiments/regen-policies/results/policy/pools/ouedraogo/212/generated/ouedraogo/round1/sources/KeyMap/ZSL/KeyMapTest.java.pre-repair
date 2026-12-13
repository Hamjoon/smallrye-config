package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class KeyMapTest {

    /* -------------------------------------------------
     *  Basic root‑value handling
     * ------------------------------------------------- */
    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> map = new KeyMap<>();

        // initially there is no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertNull(map.getRootValueOrDefault("def"));

        // put a root value
        String old = map.putRootValue("root");
        assertNull(old);
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());
        assertEquals("root", map.getRootValueOrDefault("def"));

        // replace the root value
        String prev = map.putRootValue("newRoot");
        assertEquals("root", prev);
        assertEquals("newRoot", map.getRootValue());

        // remove it
        String removed = map.removeRootValue();
        assertEquals("newRoot", removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    /* -------------------------------------------------
     *  Any‑node handling
     * ------------------------------------------------- */
    @Test
    public void testAnyNodeOperations() {
        KeyMap<String> map = new KeyMap<>();

        // initially no any node
        assertNull(map.getAny());

        // getOrCreateAny creates one lazily
        KeyMap<String> any1 = map.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, map.getAny());

        // putAny replaces the existing any node
        KeyMap<String> otherAny = new KeyMap<>();
        otherAny.putRootValue("anyRoot");
        KeyMap<String> oldAny = map.putAny(otherAny);
        assertSame(any1, oldAny);
        assertSame(otherAny, map.getAny());

        // putAnyIfAbsent does nothing when any already present
        KeyMap<String> newAny = new KeyMap<>();
        newAny.putRootValue("new");
        assertSame(otherAny, map.putAnyIfAbsent(newAny));

        // clear any and test putAnyIfAbsent
        map.putAny(null);
        assertNull(map.getAny());
        assertNull(map.putAnyIfAbsent(newAny));
        assertSame(newAny, map.getAny());
    }

    /* -------------------------------------------------
     *  Simple find / findOrAdd without wildcards or brackets
     * ------------------------------------------------- */
    @Test
    public void testFindAndFindOrAddSimplePath() {
        KeyMap<String> map = new KeyMap<>();

        // build a → b → c hierarchy
        map.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .computeIfAbsent("c", k -> new KeyMap<>())
                .putRootValue("cValue");

        // find using NameIterator
        NameIterator it = new NameIterator("a.b.c");
        KeyMap<String> found = map.find(it);
        assertNotNull(found);
        assertEquals("cValue", found.getRootValue());

        // find using a plain iterator of strings
        List<String> parts = Arrays.asList("a", "b", "c");
        KeyMap<String> found2 = map.find(parts.iterator());
        assertNotNull(found2);
        assertEquals("cValue", found2.getRootValue());

        // findOrAdd should return the same node (already exists)
        KeyMap<String> added = map.findOrAdd("a.b.c");
        assertSame(found, added);
    }

    /* -------------------------------------------------
     *  Wildcard (“*”) handling via the any‑node
     * ------------------------------------------------- */
    @Test
    public void testFindWithWildcardAnyNode() {
        KeyMap<String> map = new KeyMap<>();

        // create the any‑node and give it a child “c”
        map.getOrCreateAny().putRootValue("anyRoot");
        map.getOrCreateAny().computeIfAbsent("c", k -> new KeyMap<>()).putRootValue("cValue");

        // path “x.c” – “x” does not exist, should match the any‑node
        NameIterator it = new NameIterator("x.c");
        KeyMap<String> result = map.find(it);
        assertNotNull(result);
        assertEquals("cValue", result.getRootValue());

        // ensure that a direct lookup of “c” (without preceding segment) also works via any
        assertEquals("cValue", map.find(new NameIterator("c")).getRootValue());
    }

    /* -------------------------------------------------
     *  Bracket notation handling (list‑like indexes)
     * ------------------------------------------------- */
    @Test
    public void testBracketNotationCreateAndFind() {
        KeyMap<String> map = new KeyMap<>();

        // create a list entry “list[0]”
        map.findOrAdd("list[0]").putRootValue("zero");
        // also create a wildcard index “list[*]”
        map.findOrAdd("list[*]").putRootValue("anyIndex");

        // verify the structure
        KeyMap<String> listNode = map.get("list");
        assertNotNull(listNode);
        KeyMap<String> leftBracket = listNode.get("[");
        assertNotNull(leftBracket);
        KeyMap<String> zeroNode = leftBracket.get("0");
        assertNotNull(zeroNode);
        assertEquals("zero", zeroNode.getRootValue());

        KeyMap<String> anyNode = leftBracket.getAny();
        assertNotNull(anyNode);
        assertEquals("anyIndex", anyNode.getRootValue());

        // find using a concrete index
        assertEquals("zero", map.find(new NameIterator("list[0]")).getRootValue());

        // find using a wildcard index
        assertEquals("anyIndex", map.find(new NameIterator("list[5]")).getRootValue());
    }

    @Test
    public void testBracketInvalidIndexIsTreatedAsLiteralKey() {
        KeyMap<String> map = new KeyMap<>();

        // “bad[xyz]” is not a valid numeric/* index, should be stored as a normal key
        map.findOrAdd("bad[xyz]").putRootValue("literal");
        assertEquals("literal", map.find(new NameIterator("bad[xyz]")).getRootValue());

        // ensure that no internal “[” or “]” nodes were created
        assertNull(map.get("bad[xyz]").get("["));
    }

    /* -------------------------------------------------
     *  map(Function) – conversion of values while preserving structure
     * ------------------------------------------------- */
    @Test
    public void testMapConversionPreservesStructure() {
        KeyMap<Integer> original = new KeyMap<>();

        // build a → b with root values
        original.computeIfAbsent("a", k -> new KeyMap<>())
                .putRootValue(10);
        original.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue(20);

        // any‑node with a root value
        original.getOrCreateAny().putRootValue(99);

        // convert Integer → String (value = "val:" + number)
        Function<Integer, String> conv = i -> "val:" + i;
        KeyMap<String> converted = original.map(conv);

        // root values
        assertEquals("val:10", converted.get("a").getRootValue());
        assertEquals("val:20", converted.get("a").get("b").getRootValue());
        assertEquals("val:99", converted.getAny().getRootValue());

        // structure must be identical (no extra keys)
        assertEquals(original.keySet().size(), converted.keySet().size());
    }

    /* -------------------------------------------------
     *  putAll – merging of two maps
     * ------------------------------------------------- */
    @Test
    public void testPutAllMergesNestedMaps() {
        KeyMap<String> target = new KeyMap<>();
        target.computeIfAbsent("x", k -> new KeyMap<>()).putRootValue("xRoot");
        target.computeIfAbsent("x", k -> new KeyMap<>())
                .computeIfAbsent("y", k -> new KeyMap<>())
                .putRootValue("yRoot");

        KeyMap<String> source = new KeyMap<>();
        source.computeIfAbsent("x", k -> new KeyMap<>()).putRootValue("newXRoot"); // overrides
        source.computeIfAbsent("x", k -> new KeyMap<>())
                .computeIfAbsent("z", k -> new KeyMap<>())
                .putRootValue("zRoot"); // new sibling

        target.putAll(source);

        // “x” root value should be from source
        assertEquals("newXRoot", target.get("x").getRootValue());

        // existing child “y” must still be present
        assertEquals("yRoot", target.get("x").get("y").getRootValue());

        // new child “z” must have been added
        assertEquals("zRoot", target.get("x").get("z").getRootValue());
    }

    /* -------------------------------------------------
     *  keySet – full dotted paths
     * ------------------------------------------------- */
    @Test
    public void testKeySetProducesFullPaths() {
        KeyMap<String> map = new KeyMap<>();

        // a.b.c with a leaf value
        map.findOrAdd("a.b.c").putRootValue("leaf");
        // a.d (no leaf value)
        map.findOrAdd("a.d");
        // any node with a value
        map.getOrCreateAny().putRootValue("anyRoot");

        Set<String> keys = map.keySet();

        // Expected paths:
        //  a.b.c (leaf)
        //  a.d (no leaf, but has a map entry)
        //  any (represented as "(any)" is not part of keySet, but the any node's root value should be exposed as its own key)
        // Since keySet adds a key when hasRootValue(key) is true, we expect the any node to appear as "(any)"? The implementation only adds keys for entries that have root values; any is not a map entry, so we only check for explicit keys.
        assertTrue(keys.contains("a.b.c"));
        assertTrue(keys.contains("a.d"));
        // The any node root value is not represented as a dotted key; it is only reachable via getAny()
        assertFalse(keys.contains("(any)"));
    }

    /* -------------------------------------------------
     *  toString – basic sanity check
     * ------------------------------------------------- */
    @Test
    public void testToStringContainsStructureAndValues() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        map.findOrAdd("alpha").putRootValue("A");
        map.findOrAdd("beta.gamma").putRootValue("BG");

        String s = map.toString();

        // root value
        assertTrue(s.contains("value=root"));
        // child entries
        assertTrue(s.contains("alpha=>"));
        assertTrue(s.contains("beta=>"));
        assertTrue(s.contains("gamma=>"));
        // leaf values
        assertTrue(s.contains("value=A"));
        assertTrue(s.contains("value=BG"));
    }

    /* -------------------------------------------------
     *  Additional coverage for findRootValue / hasRootValue overloads
     * ------------------------------------------------- */
    @Test
    public void testFindRootValueAndHasRootValueOverloads() {
        KeyMap<String> map = new KeyMap<>();

        // a.b with a root value
        map.findOrAdd("a.b").putRootValue("AB");

        // using NameIterator
        assertEquals("AB", map.findRootValue(new NameIterator("a.b")));
        assertTrue(map.hasRootValue(new NameIterator("a.b")));

        // using Iterable<String>
        List<String> path = Arrays.asList("a", "b");
        assertEquals("AB", map.findRootValue(new NameIterator("a.b"))); // already covered
        assertTrue(map.hasRootValue(path));

        // non‑existing path
        assertNull(map.findRootValue(new NameIterator("x.y")));
        assertFalse(map.hasRootValue(new NameIterator("x.y")));
    }
}
