package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class KeyMapTest {

    /* ----------------------------------------------------------------------
     *  1.  Public constructors (smoke test – just instantiate)
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructors() {
        new KeyMap<String>(10, 0.75f);
        new KeyMap<String>(10);
        new KeyMap<String>();
    }

    /* ----------------------------------------------------------------------
     *  2.  Root‑value handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testRootValueBasicOperations() {
        KeyMap<String> map = new KeyMap<>();

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // put a root value
        map.putRootValue("root");
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());
        assertEquals("root", map.getRootValueOrDefault("default"));

        // replace root value and check old value is returned
        String old = map.putRootValue("newRoot");
        assertEquals("root", old);
        assertEquals("newRoot", map.getRootValue());

        // remove root value
        String removed = map.removeRootValue();
        assertEquals("newRoot", removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    @Test
    public void testGetOrComputeRootValue() {
        KeyMap<String> map = new KeyMap<>();
        final int[] counter = {0};
        Supplier<String> supplier = () -> {
            counter[0]++;
            return "computed";
        };

        // first call computes
        String v1 = map.getOrComputeRootValue(supplier);
        assertEquals("computed", v1);
        assertEquals(1, counter[0]);

        // second call returns cached value, supplier not invoked again
        String v2 = map.getOrComputeRootValue(supplier);
        assertEquals("computed", v2);
        assertEquals(1, counter[0]);
    }

    @Test
    public void testRootValueWithNullAndDefaultSupplier() {
        KeyMap<String> map = new KeyMap<>();

        // supplier returns null – allowed
        map.getOrComputeRootValue(() -> null);
        assertTrue(map.hasRootValue());            // root value is now null (still considered set)
        assertNull(map.getRootValue());

        // default value when root is not set
        map.removeRootValue();                     // clear again
        assertNull(map.getRootValueOrDefault("fallback"));
    }

    /* ----------------------------------------------------------------------
     *  3.  “any” node handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testAnyNodeBasicOperations() {
        KeyMap<String> map = new KeyMap<>();

        // initially no any node
        assertNull(map.getAny());

        // putAnyIfAbsent creates it and returns null (no previous any)
        KeyMap<String> any1 = new KeyMap<>();
        assertNull(map.putAnyIfAbsent(any1));
        assertSame(any1, map.getAny());

        // putAnyIfAbsent when already present returns the existing any node
        KeyMap<String> any2 = new KeyMap<>();
        assertSame(any1, map.putAnyIfAbsent(any2));

        // putAny replaces the any node and returns the old one
        KeyMap<String> oldAny = map.putAny(any2);
        assertSame(any1, oldAny);
        assertSame(any2, map.getAny());

        // getOrCreateAny returns the current any node (creates if null)
        map.putAny(null);
        KeyMap<String> created = map.getOrCreateAny();
        assertNotNull(created);
        assertSame(created, map.getAny());
    }

    /* ----------------------------------------------------------------------
     *  4.  find / findOrAdd basic path handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testFindAndFindOrAddSimplePath() {
        KeyMap<String> map = new KeyMap<>();

        // create nodes using findOrAdd
        KeyMap<String> leaf = map.findOrAdd("a.b.c");
        assertNotNull(leaf);

        // find should locate the same leaf
        KeyMap<String> found = map.find("a.b.c");
        assertSame(leaf, found);

        // verify intermediate nodes exist
        assertNotNull(map.find("a"));
        assertNotNull(map.find("a.b"));
    }

    @Test
    public void testFindWithNameIterator() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("x.y");

        NameIterator it = new NameIterator("x.y");
        KeyMap<String> result = map.find(it);
        assertNotNull(result);
        assertEquals("y", result.getName()); // internal name of the leaf (not part of API but we can check via toString)

        // empty segment should yield null
        NameIterator emptyIt = new NameIterator("");
        assertNull(map.find(emptyIt));
    }

    @Test
    public void testFindWithBracketNotation() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("list[0].value");

        // locate leaf
        KeyMap<String> leaf = map.find("list[0].value");
        assertNotNull(leaf);
        leaf.putRootValue("leafValue");
        assertEquals("leafValue", leaf.getRootValue());

        // ensure that an invalid index is treated as a plain key
        map.findOrAdd("bad[xyz]");
        assertNotNull(map.find("bad[xyz]"));
        // the above should not be split into sub‑nodes; the whole string is the key
        assertNull(map.find("bad").find("["));
    }

    @Test
    public void testWildcardAnyNode() {
        KeyMap<String> map = new KeyMap<>();

        // create a wildcard node
        map.findOrAdd("*").putRootValue("anyRoot");

        // find using wildcard should return the same node
        KeyMap<String> anyFound = map.find("*");
        assertNotNull(anyFound);
        assertEquals("anyRoot", anyFound.getRootValue());

        // find a concrete key that does not exist should return null even if any exists
        assertNull(map.find("concrete"));
    }

    /* ----------------------------------------------------------------------
     *  5.  findRootValue / hasRootValue helpers
     * ---------------------------------------------------------------------- */
    @Test
    public void testFindRootValueAndHasRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("parent.child").putRootValue("childVal");

        assertTrue(map.hasRootValue("parent.child"));
        assertEquals("childVal", map.findRootValue("parent.child"));

        // non‑existing path
        assertFalse(map.hasRootValue("parent.missing"));
        assertNull(map.findRootValue("parent.missing"));
    }

    /* ----------------------------------------------------------------------
     *  6.  map conversion (generic mapping)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMapConversionSimple() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("root");
        source.findOrAdd("a").putRootValue("alpha");
        source.findOrAdd("b.c").putRootValue("beta");

        // conversion: String -> its length
        Function<String, Integer> lengthFn = String::length;
        KeyMap<Integer> mapped = source.map(lengthFn);

        assertEquals(Integer.valueOf(4), mapped.getRootValue()); // "root".length()
        assertEquals(Integer.valueOf(5), mapped.find("a").getRootValue()); // "alpha".length()
        assertEquals(Integer.valueOf(4), mapped.find("b.c").getRootValue()); // "beta".length()
    }

    @Test
    public void testMapConversionWithParam() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("foo");

        BiFunction<String, String, String> concat = (prefix, val) -> prefix + ":" + val;
        KeyMap<String> mapped = source.map("prefix", concat);

        assertEquals("prefix:foo", mapped.getRootValue());
    }

    /* ----------------------------------------------------------------------
     *  7.  putAll merging behaviour
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAllMergesChildrenAndAny() {
        KeyMap<String> base = new KeyMap<>();
        base.putRootValue("baseRoot");
        base.findOrAdd("common").putRootValue("baseCommon");
        base.findOrAdd("uniqueBase").putRootValue("ub");

        KeyMap<String> other = new KeyMap<>();
        other.putRootValue("otherRoot");
        other.findOrAdd("common").putRootValue("otherCommon"); // should overwrite child root
        other.findOrAdd("uniqueOther").putRootValue("uo");
        // create any node in other
        other.getOrCreateAny().putRootValue("anyRoot");

        base.putAll(other);

        // root value of base stays unchanged (putAll does not replace root value)
        assertEquals("baseRoot", base.getRootValue());

        // child "common" should have the value from other (merged)
        assertEquals("otherCommon", base.find("common").getRootValue());

        // unique nodes from both maps should exist
        assertEquals("ub", base.find("uniqueBase").getRootValue());
        assertEquals("uo", base.find("uniqueOther").getRootValue());

        // any node should be merged
        assertNotNull(base.getAny());
        assertEquals("anyRoot", base.getAny().getRootValue());
    }

    @Test
    public void testPutAllWithPlainMap() {
        KeyMap<String> map = new KeyMap<>();
        Map<String, KeyMap<String>> plain = new HashMap<>();
        KeyMap<String> child = new KeyMap<>();
        child.putRootValue("child");
        plain.put("plainKey", child);

        map.putAll(plain);
        assertEquals("child", map.find("plainKey").getRootValue());
    }

    /* ----------------------------------------------------------------------
     *  8.  keySet generation (dot / bracket concatenation)
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetProducesCorrectCompositeKeys() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a.b").putRootValue("v1");
        map.findOrAdd("a.c").putRootValue("v2");
        map.findOrAdd("list[0].x").putRootValue("v3");

        Set<String> keys = map.keySet();

        // expected composite keys
        assertThat(keys, hasItems("a.b", "a.c", "list[0].x"));
        // size should match number of leaf nodes with values
        assertEquals(3, keys.size());
    }

    /* ----------------------------------------------------------------------
     *  9.  toString representation
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringWhenEmpty() {
        KeyMap<String> map = new KeyMap<>();
        String s = map.toString();
        assertThat(s, containsString("no value"));
        assertThat(s, startsWith("KeyMap("));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringWithValuesAndChildren() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        map.findOrAdd("child").putRootValue("cval");
        String s = map.toString();

        assertThat(s, containsString("value=root"));
        assertThat(s, containsString("child=>"));
        assertThat(s, containsString("value=cval"));
    }

    /* ----------------------------------------------------------------------
     *  10.  get(String, int, int) overload
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetWithOffsets() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("segment");
        // retrieve using substring offsets
        KeyMap<String> result = map.get("xxsegmentyy", 2, 7); // "segment"
        assertNotNull(result);
        assertSame(map.find("segment"), result);
    }

    /* ----------------------------------------------------------------------
     *  11.  findOrAdd overloads (array, iterator, iterable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testFindOrAddArrayAndIteratorVariants() {
        KeyMap<String> map = new KeyMap<>();

        // varargs
        map.findOrAdd("p", "q", "r");
        assertNotNull(map.find("p.q.r"));

        // array segment with offset/len
        String[] keys = {"x", "y", "z"};
        map.findOrAdd(keys, 0, 3);
        assertNotNull(map.find("x.y.z"));

        // iterator
        List<String> list = Arrays.asList("i", "j");
        map.findOrAdd(list.iterator());
        assertNotNull(map.find("i.j"));
    }

    /* ----------------------------------------------------------------------
     *  12.  Edge cases for invalid inputs (nulls, empty strings)
     * ---------------------------------------------------------------------- */
    @Test
    public void testEdgeCasesForNullAndEmptySegments() {
        KeyMap<String> map = new KeyMap<>();

        // empty path – find returns this map (root)
        assertSame(map, map.find(""));
        assertSame(map, map.findOrAdd(""));

        // null values are not allowed as keys in the underlying HashMap – 
        // the class does not guard against null, so we expect a NullPointerException
        try {
            map.put(null, new KeyMap<>());
            fail("Expected NullPointerException when putting null key");
        } catch (NullPointerException expected) {
        }

        // supplier that throws – getOrComputeRootValue should propagate the exception
        try {
            map.getOrComputeRootValue(() -> {
                throw new IllegalStateException("boom");
            });
            fail("Expected IllegalStateException from supplier");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
