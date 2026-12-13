package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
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

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // put a root value
        String old = map.putRootValue("root");
        assertNull(old);
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // replace root value
        old = map.putRootValue("newRoot");
        assertEquals("root", old);
        assertEquals("newRoot", map.getRootValue());

        // remove root value
        String removed = map.removeRootValue();
        assertEquals("newRoot", removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());

        // compute if absent
        Supplier<String> supplier = () -> "computed";
        String computed = map.getOrComputeRootValue(supplier);
        assertEquals("computed", computed);
        // second call must not invoke supplier again
        Supplier<String> failingSupplier = () -> { throw new IllegalStateException("should not be called"); };
        assertEquals("computed", map.getOrComputeRootValue(failingSupplier));
    }

    /* -------------------------------------------------
     *  Any‑node handling
     * ------------------------------------------------- */
    @Test
    public void testAnyNodeOperations() {
        KeyMap<String> map = new KeyMap<>();

        // initially any is null
        assertNull(map.getAny());

        // getOrCreateAny creates it lazily
        KeyMap<String> any1 = map.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, map.getAny());

        // putAny replaces it and returns the old one
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> oldAny = map.putAny(newAny);
        assertSame(any1, oldAny);
        assertSame(newAny, map.getAny());

        // putAnyIfAbsent does not replace when already present
        KeyMap<String> anotherAny = new KeyMap<>();
        KeyMap<String> returned = map.putAnyIfAbsent(anotherAny);
        assertSame(newAny, returned);
        assertSame(newAny, map.getAny());

        // clear any and test putAnyIfAbsent inserts
        map.putAny(null);
        assertNull(map.getAny());
        returned = map.putAnyIfAbsent(anotherAny);
        assertNull(returned);
        assertSame(anotherAny, map.getAny());
    }

    /* -------------------------------------------------
     *  Simple dot‑separated path find / findOrAdd
     * ------------------------------------------------- */
    @Test
    public void testFindAndFindOrAddSimplePath() {
        KeyMap<String> map = new KeyMap<>();

        // Build a hierarchy a.b.c with root value "leaf"
        map.findOrAdd("a.b.c").putRootValue("leaf");

        // Find using string path
        KeyMap<String> found = map.find("a.b.c");
        assertNotNull(found);
        assertEquals("leaf", found.getRootValue());

        // Find using NameIterator
        NameIterator it = new NameIterator("a.b.c");
        found = map.find(it);
        assertNotNull(found);
        assertEquals("leaf", found.getRootValue());

        // Find using Iterable<String>
        List<String> parts = Arrays.asList("a", "b", "c");
        found = map.find(parts);
        assertNotNull(found);
        assertEquals("leaf", found.getRootValue());

        // Non‑existent path returns null
        assertNull(map.find("a.x.c"));
    }

    /* -------------------------------------------------
     *  Wildcard (“*”) handling via any‑node
     * ------------------------------------------------- */
    @Test
    public void testWildcardAnyNodeResolution() {
        KeyMap<String> map = new KeyMap<>();

        // a.*.c should resolve through any node under “a”
        map.findOrAdd("a.*.c").putRootValue("wild");

        // Direct lookup using wildcard
        assertEquals("wild", map.find("a.*.c").getRootValue());

        // Lookup using concrete key that falls back to any
        map.findOrAdd("a.specific.d").putRootValue("specific");
        assertEquals("wild", map.find("a.specific.c").getRootValue());

        // The any‑node itself can hold a value
        map.findOrAdd("a.*").putRootValue("anyUnderA");
        assertEquals("anyUnderA", map.find("a.*").getRootValue());
    }

    /* -------------------------------------------------
     *  Bracket‑notation (array) handling
     * ------------------------------------------------- */
    @Test
    public void testBracketNotationAndIndexWildcard() {
        KeyMap<String> map = new KeyMap<>();

        // Build list[0].value and list[1].value
        map.findOrAdd("list[0].value").putRootValue("zero");
        map.findOrAdd("list[1].value").putRootValue("one");

        // Direct lookups
        assertEquals("zero", map.find("list[0].value").getRootValue());
        assertEquals("one", map.find("list[1].value").getRootValue());

        // Wildcard index
        assertEquals("zero", map.find("list[*].value").getRootValue());

        // Wildcard name before brackets
        map.findOrAdd("*[2].foo").putRootValue("starIndex");
        assertEquals("starIndex", map.find("*[2].foo").getRootValue());

        // Invalid index (non‑numeric, non‑wildcard) should be treated as a literal key
        map.findOrAdd("bad[abc]").putRootValue("bad");
        assertEquals("bad", map.find("bad[abc]").getRootValue());
        // Searching for bad[123] should NOT match the literal key
        assertNull(map.find("bad[123]"));
    }

    /* -------------------------------------------------
     *  hasRootValue overloads (String, NameIterator, Iterable)
     * ------------------------------------------------- */
    @Test
    public void testHasRootValueOverloads() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("x.y").putRootValue("val");

        // String overload
        assertTrue(map.hasRootValue("x.y"));
        assertFalse(map.hasRootValue("x.z"));

        // NameIterator overload
        NameIterator it = new NameIterator("x.y");
        assertTrue(map.hasRootValue(it));

        // Iterable overload
        List<String> parts = Arrays.asList("x", "y");
        assertTrue(map.hasRootValue(parts));
    }

    /* -------------------------------------------------
     *  map() – transform values while preserving structure
     * ------------------------------------------------- */
    @Test
    public void testMapTransformation() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue(1);
        source.findOrAdd("b.c").putRootValue(2);
        source.findOrAdd("list[0]").putRootValue(3);
        source.findOrAdd("*").putRootValue(99); // any node

        // Convert Integer -> String by prefixing "val-"
        Function<Integer, String> conv = i -> "val-" + i;
        KeyMap<String> mapped = source.map(conv);

        // Verify structure and transformed values
        assertEquals("val-1", mapped.find("a").getRootValue());
        assertEquals("val-2", mapped.find("b.c").getRootValue());
        assertEquals("val-3", mapped.find("list[0]").getRootValue());
        assertEquals("val-99", mapped.getAny().getRootValue());

        // Ensure original map is unchanged
        assertEquals(Integer.valueOf(1), source.find("a").getRootValue());
    }

    /* -------------------------------------------------
     *  putAll merging behaviour (KeyMap overload)
     * ------------------------------------------------- */
    @Test
    public void testPutAllMerges() {
        KeyMap<String> base = new KeyMap<>();
        base.findOrAdd("common").putRootValue("base");
        base.findOrAdd("uniqueBase").putRootValue("onlyBase");
        base.findOrAdd("shared.sub").putRootValue("baseSub");

        KeyMap<String> other = new KeyMap<>();
        other.findOrAdd("common").putRootValue("other");
        other.findOrAdd("uniqueOther").putRootValue("onlyOther");
        other.findOrAdd("shared.sub").putRootValue("otherSub");

        // Merge other into base
        base.putAll(other);

        // Values from other replace those in base for same keys
        assertEquals("other", base.find("common").getRootValue());
        assertEquals("onlyBase", base.find("uniqueBase").getRootValue());
        assertEquals("onlyOther", base.find("uniqueOther").getRootValue());
        assertEquals("otherSub", base.find("shared.sub").getRootValue());

        // Ensure deep merge (sub‑maps merged, not replaced)
        base.findOrAdd("deep.x").putRootValue("x");
        other.findOrAdd("deep.y").putRootValue("y");
        base.putAll(other);
        assertEquals("x", base.find("deep.x").getRootValue());
        assertEquals("y", base.find("deep.y").getRootValue());
    }

    /* -------------------------------------------------
     *  putAll(Map) overload – delegate to KeyMap version when possible
     * ------------------------------------------------- */
    @Test
    public void testPutAllMapOverloadWithKeyMap() {
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("a").putRootValue("alpha");
        src.findOrAdd("b").putRootValue("beta");

        // Pass a KeyMap as generic Map
        target.putAll((Map<String, KeyMap<String>>) src);

        assertEquals("alpha", target.find("a").getRootValue());
        assertEquals("beta", target.find("b").getRootValue());
    }

    /* -------------------------------------------------
     *  keySet() – flattened representation of nested keys
     * ------------------------------------------------- */
    @Test
    public void testKeySetFlattenedKeys() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a.b").putRootValue("v1");
        map.findOrAdd("a.c[0]").putRootValue("v2");
        map.findOrAdd("a.c[1]").putRootValue("v3");
        map.findOrAdd("*").putRootValue("anyRoot");

        Set<String> keys = map.keySet();

        // Expected flattened keys
        Set<String> expected = new HashSet<>(Arrays.asList(
                "a.b",
                "a.c[0]",
                "a.c[1]",
                // any node appears as "(any)" internally, but its root value should be exposed as just "*"
                "*"
        ));

        // Because keySet adds entries for each leaf with a root value,
        // we ensure all expected keys are present (order not important)
        assertTrue(keys.containsAll(expected));
        // No extra keys that do not correspond to leaf values
        assertEquals(expected.size(), keys.size());
    }

    /* -------------------------------------------------
     *  toString() – basic sanity check of representation
     * ------------------------------------------------- */
    @Test
    public void testToStringRepresentation() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("x").putRootValue("X");
        map.findOrAdd("y.z").putRootValue("YZ");
        map.findOrAdd("*").putRootValue("ANY");

        String s = map.toString();

        // Basic checks – contains class name, root values, and structural markers
        assertTrue(s.startsWith("KeyMap("));
        assertTrue(s.contains("value=X"));
        assertTrue(s.contains("value=YZ"));
        assertTrue(s.contains("value=ANY"));
        assertTrue(s.contains("=>"));
        assertTrue(s.endsWith("}"));
    }

    /* -------------------------------------------------
     *  Edge case – empty segment or malformed path should yield null
     * ------------------------------------------------- */
    @Test
    public void testFindWithEmptyOrMalformedSegments() {
        KeyMap<String> map = new KeyMap<>();
        // Empty segment (two dots) – should return null
        assertNull(map.find("a..b"));

        // Path ending with a dot – also null
        assertNull(map.find("a.b."));

        // Bracket without closing – treated as literal key
        map.findOrAdd("broken[").putRootValue("broken");
        assertEquals("broken", map.find("broken[").getRootValue());
    }

    /* -------------------------------------------------
     *  Verify get(String, int, int) delegates to substring version
     * ------------------------------------------------- */
    @Test
    public void testGetWithOffsets() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("segment").putRootValue("value");

        // Using offsets to retrieve the same sub‑key
        KeyMap<String> sub = map.get("prefix.segment.suffix", 7, 7); // "segment"
        assertNotNull(sub);
        assertEquals("value", sub.getRootValue());
    }

    /* -------------------------------------------------
     *  Verify that findOrAdd with array arguments works correctly
     * ------------------------------------------------- */
    @Test
    public void testFindOrAddVarargsAndArraySlice() {
        KeyMap<String> map = new KeyMap<>();
        String[] parts = new String[]{"p", "q", "r"};
        map.findOrAdd(parts).putRootValue("pqr");
        assertEquals("pqr", map.find("p.q.r").getRootValue());

        // Slice version
        map.findOrAdd(parts, 1, 2).putRootValue("qr");
        assertEquals("qr", map.find("q.r").getRootValue());
    }

    /* -------------------------------------------------
     *  Verify that findOrAdd with iterator respects wildcards and brackets
     * ------------------------------------------------- */
    @Test
    public void testFindOrAddIteratorComplex() {
        KeyMap<String> map = new KeyMap<>();
        List<String> path = Arrays.asList("arr[0]", "*", "leaf");
        map.findOrAdd(path.iterator()).putRootValue("complex");

        // The structure should be reachable via the same iterator path
        assertEquals("complex", map.find(path.iterator()).getRootValue());

        // Wildcard in middle should resolve through any node
        assertEquals("complex", map.find("arr[0].anyKey.leaf").getRootValue());
    }
}
