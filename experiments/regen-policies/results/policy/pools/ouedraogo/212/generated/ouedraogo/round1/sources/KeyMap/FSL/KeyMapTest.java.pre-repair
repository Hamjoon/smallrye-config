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
     *  Root value handling
     * ------------------------------------------------- */
    @Test
    public void testRootValueLifecycle() {
        KeyMap<Integer> map = new KeyMap<>();

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertNull(map.getRootValueOrDefault(42));

        // put a root value
        Integer old = map.putRootValue(7);
        assertNull(old);
        assertTrue(map.hasRootValue());
        assertEquals(Integer.valueOf(7), map.getRootValue());
        assertEquals(Integer.valueOf(7), map.getRootValueOrDefault(42));

        // replace root value
        old = map.putRootValue(9);
        assertEquals(Integer.valueOf(7), old);
        assertEquals(Integer.valueOf(9), map.getRootValue());

        // remove root value
        Integer removed = map.removeRootValue();
        assertEquals(Integer.valueOf(9), removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());

        // getOrComputeRootValue should compute only once
        Supplier<Integer> supplier = () -> 100;
        Integer computed = map.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(100), computed);
        // second call returns cached value, supplier not called again
        Integer cached = map.getOrComputeRootValue(() -> {
            fail("Supplier should not be invoked when value already present");
            return -1;
        });
        assertEquals(Integer.valueOf(100), cached);
    }

    /* -------------------------------------------------
     *  Any child handling
     * ------------------------------------------------- */
    @Test
    public void testAnyChildOperations() {
        KeyMap<String> map = new KeyMap<>();

        // initially no any child
        assertNull(map.getAny());

        // getOrCreateAny creates one
        KeyMap<String> any1 = map.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, map.getAny());

        // putAny replaces it
        KeyMap<String> otherAny = new KeyMap<>();
        KeyMap<String> oldAny = map.putAny(otherAny);
        assertSame(any1, oldAny);
        assertSame(otherAny, map.getAny());

        // putAnyIfAbsent does not replace existing any
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> returned = map.putAnyIfAbsent(newAny);
        assertSame(otherAny, returned);
        assertSame(otherAny, map.getAny());

        // clear any and test putAnyIfAbsent inserts when absent
        map.putAny(null);
        assertNull(map.getAny());
        returned = map.putAnyIfAbsent(newAny);
        assertNull(returned);
        assertSame(newAny, map.getAny());
    }

    /* -------------------------------------------------
     *  Simple find / findRootValue / hasRootValue
     * ------------------------------------------------- */
    @Test
    public void testFindSimplePath() {
        KeyMap<String> root = new KeyMap<>();

        // build a.b.c with root value at c
        KeyMap<String> leaf = root.findOrAdd("a", "b", "c");
        leaf.putRootValue("value-c");

        // find via NameIterator
        NameIterator it = new NameIterator("a.b.c");
        KeyMap<String> found = root.find(it);
        assertNotNull(found);
        assertSame(leaf, found);
        assertEquals("value-c", found.getRootValue());

        // findRootValue shortcut
        assertEquals("value-c", root.findRootValue("a.b.c"));
        assertTrue(root.hasRootValue("a.b.c"));
    }

    /* -------------------------------------------------
     *  Wildcard (*) handling (any child)
     * ------------------------------------------------- */
    @Test
    public void testWildcardAnyResolution() {
        KeyMap<String> root = new KeyMap<>();

        // set a value on the any child
        KeyMap<String> any = root.getOrCreateAny();
        any.putRootValue("any-value");

        // look up a non‑existent key – should resolve to the any child
        NameIterator it = new NameIterator("unknown");
        KeyMap<String> result = root.find(it);
        assertNotNull(result);
        assertSame(any, result);
        assertEquals("any-value", result.getRootValue());

        // hasRootValue should also work through wildcard
        assertTrue(root.hasRootValue("unknown"));
        assertEquals("any-value", root.findRootValue("unknown"));
    }

    /* -------------------------------------------------
     *  Index handling – valid and invalid indices
     * ------------------------------------------------- */
    @Test
    public void testFindWithValidIndex() {
        KeyMap<String> root = new KeyMap<>();

        // create list[0] using a NameIterator (the parser will treat the whole segment)
        NameIterator it = new NameIterator("list[0]");
        KeyMap<String> leaf = root.findOrAdd(it);
        leaf.putRootValue("zero");

        // retrieve via find()
        NameIterator findIt = new NameIterator("list[0]");
        KeyMap<String> found = root.find(findIt);
        assertNotNull(found);
        assertEquals("zero", found.getRootValue());

        // verify that keySet contains the indexed representation
        Set<String> keys = root.keySet();
        assertTrue(keys.contains("list[0]"));
    }

    @Test
    public void testFindWithInvalidIndexFallsBackToPlainKey() {
        KeyMap<String> root = new KeyMap<>();

        // "list[foo]" is not a valid numeric index, should be treated as a plain key
        NameIterator it = new NameIterator("list[foo]");
        KeyMap<String> leaf = root.findOrAdd(it);
        leaf.putRootValue("invalid");

        // find should still locate the same map
        KeyMap<String> found = root.find(new NameIterator("list[foo]"));
        assertNotNull(found);
        assertEquals("invalid", found.getRootValue());

        // keySet should contain the raw segment
        Set<String> keys = root.keySet();
        assertTrue(keys.contains("list[foo]"));
    }

    /* -------------------------------------------------
     *  findOrAdd overloads (array & iterator)
     * ------------------------------------------------- */
    @Test
    public void testFindOrAddArrayAndIterator() {
        KeyMap<Integer> root = new KeyMap<>();

        // using varargs overload
        KeyMap<Integer> leaf1 = root.findOrAdd(new String[]{"x", "y", "z"});
        leaf1.putRootValue(123);

        // using iterator overload
        List<String> path = Arrays.asList("x", "y", "z");
        KeyMap<Integer> leaf2 = root.findOrAdd(path.iterator());
        assertSame(leaf1, leaf2);
        assertEquals(Integer.valueOf(123), leaf2.getRootValue());
    }

    /* -------------------------------------------------
     *  map conversion (generic mapping)
     * ------------------------------------------------- */
    @Test
    public void testMapConversionPreservesStructure() {
        KeyMap<Integer> root = new KeyMap<>();

        // build a structure: a.b=1, a.c=2, any=99
        root.findOrAdd("a", "b").putRootValue(1);
        root.findOrAdd("a", "c").putRootValue(2);
        root.getOrCreateAny().putRootValue(99);

        // conversion: Integer -> String
        BiFunction<Object, Integer, String> conv = (p, v) -> "val-" + v;
        @SuppressWarnings("unchecked")
        KeyMap<String> mapped = root.map(conv);

        // verify same keys exist and values converted
        assertEquals("val-1", mapped.findRootValue("a.b"));
        assertEquals("val-2", mapped.findRootValue("a.c"));
        assertEquals("val-99", mapped.findRootValue("unknown")); // via any
        // root of mapped should have no root value (original root had none)
        assertFalse(mapped.hasRootValue());
    }

    /* -------------------------------------------------
     *  putAll merging behaviour
     * ------------------------------------------------- */
    @Test
    public void testPutAllMergesChildrenAndAny() {
        KeyMap<String> map1 = new KeyMap<>();
        map1.findOrAdd("a", "b").putRootValue("v1");
        map1.getOrCreateAny().putRootValue("any1");

        KeyMap<String> map2 = new KeyMap<>();
        map2.findOrAdd("a", "c").putRootValue("v2");
        map2.getOrCreateAny().putRootValue("any2");

        // merge map2 into map1
        map1.putAll(map2);

        // both child branches should be present
        assertEquals("v1", map1.findRootValue("a.b"));
        assertEquals("v2", map1.findRootValue("a.c"));

        // any child should keep original root value (any1) because map1 already had one
        assertEquals("any1", map1.getAny().getRootValue());

        // merging a child that already exists should merge recursively
        map2.findOrAdd("a", "b").putRootValue("v1-modified");
        map1.putAll(map2);
        assertEquals("v1-modified", map1.findRootValue("a.b"));
    }

    /* -------------------------------------------------
     *  keySet flattening (dot and bracket handling)
     * ------------------------------------------------- */
    @Test
    public void testKeySetFlattening() {
        KeyMap<String> root = new KeyMap<>();

        // simple dot hierarchy
        root.findOrAdd("x", "y").putRootValue("val1");

        // bracket hierarchy
        root.findOrAdd(new NameIterator("list[0]")).putRootValue("zero");
        root.findOrAdd(new NameIterator("list[1]")).putRootValue("one");

        // mixed hierarchy with bracket inside a dot path
        root.findOrAdd("map", "inner[2]").putRootValue("two");

        Set<String> keys = root.keySet();

        // expected flattened keys
        assertTrue(keys.contains("x.y"));
        assertTrue(keys.contains("list[0]"));
        assertTrue(keys.contains("list[1]"));
        assertTrue(keys.contains("map.inner[2]"));
    }

    /* -------------------------------------------------
     *  toString representation
     * ------------------------------------------------- */
    @Test
    public void testToStringContainsStructure() {
        KeyMap<Integer> root = new KeyMap<>();
        root.putRootValue(42);
        root.findOrAdd("a").putRootValue(1);
        root.findOrAdd("b", "c").putRootValue(2);
        root.getOrCreateAny().putRootValue(99);

        String s = root.toString();

        // root value
        assertTrue(s.contains("value=42"));

        // children keys
        assertTrue(s.contains("a=>"));
        assertTrue(s.contains("b=>"));
        assertTrue(s.contains("(any)=>"));

        // leaf values
        assertTrue(s.contains("value=1"));
        assertTrue(s.contains("value=2"));
        assertTrue(s.contains("value=99"));
    }

    /* -------------------------------------------------
     *  Additional edge cases for find with Iterator / Iterable
     * ------------------------------------------------- */
    @Test
    public void testFindWithIteratorAndIterable() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("p", "q").putRootValue("pq");

        // iterator path
        List<String> path = Arrays.asList("p", "q");
        KeyMap<String> foundIter = root.find(path.iterator());
        assertNotNull(foundIter);
        assertEquals("pq", foundIter.getRootValue());

        // iterable path
        KeyMap<String> foundIterable = root.find(path);
        assertNotNull(foundIterable);
        assertEquals("pq", foundIterable.getRootValue());
    }

    /* -------------------------------------------------
     *  Verify that findOrDefault correctly handles empty segment
     * ------------------------------------------------- */
    @Test
    public void testFindEmptySegmentReturnsNull() {
        KeyMap<String> root = new KeyMap<>();
        // empty segment should cause null result according to find()
        NameIterator it = new NameIterator("");
        assertNull(root.find(it));
    }
}
