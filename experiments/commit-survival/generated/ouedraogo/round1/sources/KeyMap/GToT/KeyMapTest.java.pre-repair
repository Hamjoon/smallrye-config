package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.*;

public class KeyMapTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    private static KeyMap<String> createSimpleMap() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        map.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("aRoot");
        map.computeIfAbsent("b", k -> new KeyMap<>()).putRootValue("bRoot");
        map.computeIfAbsent("c", k -> new KeyMap<>()).putRootValue("cRoot");
        return map;
    }

    private static void assertContainsExactly(Set<String> actual, String... expected) {
        assertEquals("Expected set size mismatch", expected.length, actual.size());
        for (String e : expected) {
            assertTrue("Missing expected key: " + e, actual.contains(e));
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Constructors and basic put/get behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructor() {
        KeyMap<String> map = new KeyMap<>();
        assertNotNull(map);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    @Test
    public void testConstructorWithCapacityAndLoadFactor() {
        KeyMap<String> map = new KeyMap<>(10, 0.75f);
        assertNotNull(map);
        map.putRootValue("value");
        assertTrue(map.hasRootValue());
        assertEquals("value", map.getRootValue());
    }

    @Test
    public void testPutAndGetRootValue() {
        KeyMap<String> map = new KeyMap<>();
        assertNull(map.putRootValue("first"));
        assertTrue(map.hasRootValue());
        assertEquals("first", map.getRootValue());

        // replace existing root value
        assertEquals("first", map.putRootValue("second"));
        assertEquals("second", map.getRootValue());
    }

    @Test
    public void testGetRootValueOrDefault() {
        KeyMap<String> map = new KeyMap<>();
        assertEquals("default", map.getRootValueOrDefault("default"));
        map.putRootValue("real");
        assertEquals("real", map.getRootValueOrDefault("default"));
    }

    @Test
    public void testGetOrComputeRootValue() {
        KeyMap<String> map = new KeyMap<>();
        Supplier<String> supplier = Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("computed");

        String v1 = map.getOrComputeRootValue(supplier);
        String v2 = map.getOrComputeRootValue(supplier);

        assertEquals("computed", v1);
        assertEquals("computed", v2);
        // supplier should be called only once
        Mockito.verify(supplier, Mockito.times(1)).get();
    }

    @Test
    public void testRemoveRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("toRemove");
        assertEquals("toRemove", map.removeRootValue());
        assertFalse(map.hasRootValue());
        assertNull(map.removeRootValue()); // removing when absent returns null
    }

    /* ----------------------------------------------------------------------
     * 2. Any‑node handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testAnyNodeCreationAndRetrieval() {
        KeyMap<String> map = new KeyMap<>();
        assertNull(map.getAny());

        KeyMap<String> any = map.getOrCreateAny();
        assertNotNull(any);
        assertSame(any, map.getAny());

        // putAny should replace and return previous any
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> oldAny = map.putAny(newAny);
        assertSame(any, oldAny);
        assertSame(newAny, map.getAny());

        // putAnyIfAbsent should not replace when any already present
        KeyMap<String> anotherAny = new KeyMap<>();
        assertSame(newAny, map.putAnyIfAbsent(anotherAny));
        assertSame(newAny, map.getAny());

        // when any is null, putAnyIfAbsent returns null and sets it
        KeyMap<String> fresh = new KeyMap<>();
        assertNull(fresh.putAnyIfAbsent(newAny));
        assertSame(newAny, fresh.getAny());
    }

    /* ----------------------------------------------------------------------
     * 3. Segment based get methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetWithSubstring() {
        KeyMap<String> map = new KeyMap<>();
        map.computeIfAbsent("segment", k -> new KeyMap<>()).putRootValue("segVal");
        // key "segment" with offsets 0, len 3 -> "seg"
        // Since there is no child named "seg", should return null
        assertNull(map.get("segment", 0, 3));
        // Full key should work
        assertNotNull(map.get("segment", 0, 7));
    }

    /* ----------------------------------------------------------------------
     * 4. find / findOrAdd behaviours (including wildcards and indexed segments)
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindSimplePath() {
        KeyMap<String> map = new KeyMap<>();
        map.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("valueAB");

        NameIterator ni = new NameIterator("a.b");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("valueAB", result.getRootValue());
    }

    @Test
    public void testFindWithWildcardAnyNode() {
        KeyMap<String> map = new KeyMap<>();
        // any node under root
        map.getOrCreateAny().putRootValue("anyRoot");
        // specific path should resolve to any when wildcard used
        NameIterator ni = new NameIterator("*");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("anyRoot", result.getRootValue());
    }

    @Test
    public void testFindWithIndexedSegmentValid() {
        KeyMap<String> map = new KeyMap<>();
        // Build structure: foo[0] => bar => (root value)
        map.computeIfAbsent("foo", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .computeIfAbsent("bar", k -> new KeyMap<>())
                .putRootValue("indexed");

        NameIterator ni = new NameIterator("foo[0].bar");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("indexed", result.getRootValue());
    }

    @Test
    public void testFindWithIndexedSegmentInvalidIndexShouldTreatAsLiteral() {
        KeyMap<String> map = new KeyMap<>();
        // "foo[bad]" should be treated as a literal key because "bad" is not a number nor "*"
        map.computeIfAbsent("foo[bad]", k -> new KeyMap<>()).putRootValue("literal");
        NameIterator ni = new NameIterator("foo[bad]");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("literal", result.getRootValue());
    }

    @Test
    public void testFindOrAddCreatesMissingNodes() {
        KeyMap<String> map = new KeyMap<>();
        // Path does not exist yet
        KeyMap<String> created = map.findOrAdd("x.y.z");
        assertNotNull(created);
        // After creation, we should be able to find it and set a root value
        created.putRootValue("deep");
        KeyMap<String> found = map.find(new NameIterator("x.y.z"));
        assertEquals("deep", found.getRootValue());
    }

    @Test
    public void testFindOrAddWithWildcardAndIndex() {
        KeyMap<String> map = new KeyMap<>();
        // Use wildcard and index
        KeyMap<String> leaf = map.findOrAdd("*[0].leaf");
        leaf.putRootValue("wildIndexed");

        // Resolve using concrete values
        KeyMap<String> any = map.getOrCreateAny(); // create any node at root
        any.computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .computeIfAbsent("leaf", k -> new KeyMap<>())
                .putRootValue("wildIndexed");

        KeyMap<String> result = map.find(new NameIterator("[0].leaf"));
        assertNotNull(result);
        assertEquals("wildIndexed", result.getRootValue());
    }

    /* ----------------------------------------------------------------------
     * 5. hasRootValue overloads
     * ---------------------------------------------------------------------- */

    @Test
    public void testHasRootValuePath() {
        KeyMap<String> map = new KeyMap<>();
        map.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("val");
        assertTrue(map.hasRootValue("a"));
        assertFalse(map.hasRootValue("b"));
    }

    @Test
    public void testHasRootValueWithIterable() {
        KeyMap<String> map = new KeyMap<>();
        map.computeIfAbsent("x", k -> new KeyMap<>())
                .computeIfAbsent("y", k -> new KeyMap<>())
                .putRootValue("xy");
        List<String> path = Arrays.asList("x", "y");
        assertTrue(map.hasRootValue(path));
        List<String> bad = Arrays.asList("x", "z");
        assertFalse(map.hasRootValue(bad));
    }

    /* ----------------------------------------------------------------------
     * 6. findRootValue convenience
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.computeIfAbsent("p", k -> new KeyMap<>())
                .computeIfAbsent("q", k -> new KeyMap<>())
                .putRootValue("pq");
        assertEquals("pq", map.findRootValue("p.q"));
        assertNull(map.findRootValue("p.r"));
    }

    /* ----------------------------------------------------------------------
     * 7. map (conversion) functionality
     * ---------------------------------------------------------------------- */

    @Test
    public void testMapConversion() {
        KeyMap<String> original = new KeyMap<>();
        original.putRootValue("root");
        original.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("alpha");
        original.computeIfAbsent("b", k -> new KeyMap<>()).putRootValue("beta");
        // any node
        original.getOrCreateAny().putRootValue("anyRoot");

        // Convert String -> Integer (length)
        KeyMap<Integer> converted = original.map(s -> s.length());

        assertEquals(Integer.valueOf(4), converted.getRootValue()); // "root".length()
        assertEquals(Integer.valueOf(5), converted.find(new NameIterator("a")).getRootValue());
        assertEquals(Integer.valueOf(4), converted.find(new NameIterator("b")).getRootValue());
        assertEquals(Integer.valueOf(7), converted.getAny().getRootValue()); // "anyRoot".length()
    }

    @Test
    public void testMapWithBiFunctionAndParam() {
        KeyMap<String> original = new KeyMap<>();
        original.putRootValue("abc");
        original.computeIfAbsent("x", k -> new KeyMap<>()).putRootValue("xyz");

        BiFunction<String, String, String> concat = (p, v) -> p + ":" + v;
        KeyMap<String> converted = original.map("prefix", concat);

        assertEquals("prefix:abc", converted.getRootValue());
        assertEquals("prefix:xyz", converted.find(new NameIterator("x")).getRootValue());
    }

    /* ----------------------------------------------------------------------
     * 8. putAll merging (including any node)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAllMergesChildMaps() {
        KeyMap<String> base = new KeyMap<>();
        base.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("base");

        KeyMap<String> other = new KeyMap<>();
        other.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("other");
        other.computeIfAbsent("new", k -> new KeyMap<>()).putRootValue("newVal");

        base.putAll(other);

        // "common" should retain original root value because putIfAbsent kept base
        assertEquals("base", base.find(new NameIterator("common")).getRootValue());
        // "new" should be added
        assertEquals("newVal", base.find(new NameIterator("new")).getRootValue());
    }

    @Test
    public void testPutAllCopiesAnyNode() {
        KeyMap<String> src = new KeyMap<>();
        src.getOrCreateAny().putRootValue("srcAny");

        KeyMap<String> dst = new KeyMap<>();
        dst.putAll(src);

        assertNotNull(dst.getAny());
        assertEquals("srcAny", dst.getAny().getRootValue());
    }

    /* ----------------------------------------------------------------------
     * 9. keySet flattening logic
     * ---------------------------------------------------------------------- */

    @Test
    public void testKeySetFlattenedKeys() {
        KeyMap<String> map = new KeyMap<>();
        // Simple hierarchy a.b, c
        map.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("valAB");
        map.computeIfAbsent("c", k -> new KeyMap<>()).putRootValue("valC");
        // Indexed segment foo[0]
        map.computeIfAbsent("foo", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("indexed");

        Set<String> keys = map.keySet();
        // Expected flattened keys:
        // a.b , c , foo[0]
        assertContainsExactly(keys, "a.b", "c", "foo[0]");
    }

    /* ----------------------------------------------------------------------
     * 10. toString representation
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsRootAndChildren() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("rootVal");
        map.computeIfAbsent("child", k -> new KeyMap<>()).putRootValue("childVal");
        map.getOrCreateAny().putRootValue("anyVal");

        String s = map.toString();

        assertThat(s, allOf(
                containsString("KeyMap(value=rootVal)"),
                containsString("child=>"),
                containsString("any=>")
        ));
    }

    /* ----------------------------------------------------------------------
     * 11. Edge case: null key handling (HashMap allows null)
     * ---------------------------------------------------------------------- */

    @Test
    public void testNullKeyInUnderlyingMap() {
        KeyMap<String> map = new KeyMap<>();
        // Directly use HashMap API to insert null key (simulating external usage)
        map.put(null, new KeyMap<>());
        assertNotNull(map.get(null));
        // getAny should still be null
        assertNull(map.getAny());
    }

    /* ----------------------------------------------------------------------
     * 12. Edge case: empty segment in find (should return null)
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindEmptySegmentReturnsNull() {
        KeyMap<String> map = new KeyMap<>();
        map.computeIfAbsent("valid", k -> new KeyMap<>()).putRootValue("ok");
        // Path with empty segment caused by leading dot
        NameIterator ni = new NameIterator(".valid");
        assertNull(map.find(ni));
    }
}
