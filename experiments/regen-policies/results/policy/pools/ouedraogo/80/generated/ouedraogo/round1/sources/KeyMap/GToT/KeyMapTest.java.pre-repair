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

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    private static <V> KeyMap<V> createSimpleMap() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        map.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("ab");
        map.computeIfAbsent("c", k -> new KeyMap<>())
                .putRootValue("cRoot");
        return (KeyMap<V>) map;
    }

    /* ----------------------------------------------------------------------
     * 1. Constructors (basic sanity)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        KeyMap<String> km = new KeyMap<>();
        assertTrue(km.isEmpty());
        assertFalse(km.hasRootValue());
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        KeyMap<String> km = new KeyMap<>(10);
        assertTrue(km.isEmpty());
    }

    @Test
    public void testConstructorWithCapacityAndLoadFactor() {
        KeyMap<String> km = new KeyMap<>(5, 0.75f);
        assertTrue(km.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 2. get(String, int, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetWithValidSubstring() {
        KeyMap<String> km = new KeyMap<>();
        km.put("foo", new KeyMap<>());
        KeyMap<String> result = km.get("foo", 0, 3);
        assertSame(km.get("foo"), result);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidOffsetsThrowsException() {
        KeyMap<String> km = new KeyMap<>();
        km.get("abc", 1, 5); // 1+5 > length => IOBE
    }

    /* ----------------------------------------------------------------------
     * 3. any‑related methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testAnyLifecycle() {
        KeyMap<String> km = new KeyMap<>();
        assertNull(km.getAny());

        KeyMap<String> anyNode = new KeyMap<>();
        anyNode.putRootValue("anyVal");
        km.putAny(anyNode);
        assertSame(anyNode, km.getAny());

        KeyMap<String> old = km.putAnyIfAbsent(new KeyMap<>());
        assertSame(anyNode, old);
        assertSame(anyNode, km.getAny());

        KeyMap<String> replaced = km.putAny(new KeyMap<>());
        assertSame(anyNode, replaced);
        assertNotSame(anyNode, km.getAny());
    }

    @Test
    public void testGetOrCreateAnyCreatesWhenAbsent() {
        KeyMap<String> km = new KeyMap<>();
        assertNull(km.getAny());
        KeyMap<String> any = km.getOrCreateAny();
        assertNotNull(any);
        assertSame(any, km.getAny());
    }

    /* ----------------------------------------------------------------------
     * 4. Root‑value handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testRootValueBasicOperations() {
        KeyMap<String> km = new KeyMap<>();
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());

        km.putRootValue("v");
        assertTrue(km.hasRootValue());
        assertEquals("v", km.getRootValue());

        String removed = km.removeRootValue();
        assertEquals("v", removed);
        assertFalse(km.hasRootValue());
    }

    @Test
    public void testGetRootValueOrDefault() {
        KeyMap<String> km = new KeyMap<>();
        assertEquals("def", km.getRootValueOrDefault("def"));
        km.putRootValue("real");
        assertEquals("real", km.getRootValueOrDefault("def"));
    }

    @Test
    public void testGetOrComputeRootValueSuppliesOnlyWhenMissing() {
        KeyMap<Integer> km = new KeyMap<>();
        Supplier<Integer> sup = new Supplier<Integer>() {
            private int cnt = 0;
            @Override public Integer get() { return ++cnt; }
        };
        assertEquals(Integer.valueOf(1), km.getOrComputeRootValue(sup));
        // second call should not invoke supplier
        assertEquals(Integer.valueOf(1), km.getOrComputeRootValue(sup));
    }

    /* ----------------------------------------------------------------------
     * 5. find(…) overloads – normal paths
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindWithSimplePath() {
        KeyMap<String> km = createSimpleMap(); // a.b => "ab", c => "cRoot"
        KeyMap<String> node = km.find("a.b");
        assertNotNull(node);
        assertEquals("ab", node.getRootValue());

        KeyMap<String> cNode = km.find(new NameIterator("c"));
        assertNotNull(cNode);
        assertEquals("cRoot", cNode.getRootValue());
    }

    @Test
    public void testFindWithWildcardAny() {
        KeyMap<String> km = new KeyMap<>();
        km.getOrCreateAny().putRootValue("anyRoot");
        assertEquals("anyRoot", km.find("*").getRootValue());
    }

    @Test
    public void testFindWithArrayIndexNotation() {
        KeyMap<String> km = new KeyMap<>();
        km.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("first");
        assertEquals("first", km.find("list[0]").getRootValue());
    }

    @Test
    public void testFindReturnsNullOnEmptySegment() {
        KeyMap<String> km = new KeyMap<>();
        km.computeIfAbsent("", k -> new KeyMap<>()); // create an empty key entry
        assertNull(km.find(""));
    }

    /* ----------------------------------------------------------------------
     * 6. findOrAdd(…) – creation paths
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindOrAddCreatesMissingSegments() {
        KeyMap<String> km = new KeyMap<>();
        KeyMap<String> created = km.findOrAdd("x.y.z");
        assertNotNull(created);
        // after creation, the leaf should be reachable via find
        assertSame(created, km.find("x.y.z"));
    }

    @Test
    public void testFindOrAddHandlesWildcardAndArrayNotation() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("arr[*].value");
        // Verify that the structure exists
        KeyMap<String> anyNode = km.find("arr[*].value");
        assertNotNull(anyNode);
        // The any-node under "arr" should be present
        assertNotNull(km.find("arr[*]"));
    }

    /* ----------------------------------------------------------------------
     * 7. findRootValue / hasRootValue overloads
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindRootValueAndHasRootValue() {
        KeyMap<String> km = createSimpleMap();
        assertEquals("ab", km.findRootValue("a.b"));
        assertTrue(km.hasRootValue("a.b"));
        assertFalse(km.hasRootValue("a"));
        assertNull(km.findRootValue("non.existent"));
    }

    /* ----------------------------------------------------------------------
     * 8. map(…) – conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testMapConvertsValues() {
        KeyMap<Integer> km = new KeyMap<>();
        km.putRootValue(10);
        km.computeIfAbsent("child", k -> new KeyMap<>()).putRootValue(20);

        Function<Integer, String> conv = Object::toString;
        KeyMap<String> mapped = km.map(conv);

        assertEquals("10", mapped.getRootValue());
        assertEquals("20", mapped.find("child").getRootValue());
    }

    @Test
    public void testMapWithParamBiFunctionAndCaching() {
        KeyMap<Integer> km = new KeyMap<>();
        km.putRootValue(5);
        km.computeIfAbsent("self", k -> km); // create a cycle (self‑reference)

        BiFunction<String, Integer, String> conv = (p, v) -> p + v;
        KeyMap<String> mapped = km.map("val:", conv);

        // Ensure the cycle does not cause StackOverflow
        assertEquals("val:5", mapped.getRootValue());
        assertSame(mapped, mapped.find("self"));
    }

    /* ----------------------------------------------------------------------
     * 9. putAll – merging maps
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAllMergesChildrenAndAny() {
        KeyMap<String> src = new KeyMap<>();
        src.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("A");
        src.getOrCreateAny().putRootValue("ANY");

        KeyMap<String> dst = new KeyMap<>();
        dst.putAll(src);

        assertEquals("A", dst.find("a").getRootValue());
        assertEquals("ANY", dst.getAny().getRootValue());
    }

    /* ----------------------------------------------------------------------
     * 10. keySet – flattened representation
     * ---------------------------------------------------------------------- */

    @Test
    public void testKeySetFlattensHierarchicalKeys() {
        KeyMap<String> km = new KeyMap<>();
        km.computeIfAbsent("parent", k -> new KeyMap<>())
                .computeIfAbsent("child", k -> new KeyMap<>())
                .putRootValue("val");
        km.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("first");

        Set<String> keys = km.keySet();
        assertTrue(keys.contains("parent.child"));
        assertTrue(keys.contains("list[0]"));
    }

    /* ----------------------------------------------------------------------
     * 11. toString – basic sanity
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsRootValueAndChildren() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("root");
        km.computeIfAbsent("x", k -> new KeyMap<>()).putRootValue("y");
        String s = km.toString();
        assertTrue(s.contains("value=root"));
        assertTrue(s.contains("x=>"));
        assertTrue(s.contains("value=y"));
    }

    /* ----------------------------------------------------------------------
     * 12. isValidIndex – private method exercised via getNext
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetNextCreatesArrayStructureWhenIndexValid() {
        KeyMap<String> km = new KeyMap<>();
        // segment with numeric index
        KeyMap<String> node = km.findOrAdd("arr[2]");
        assertNotNull(node);
        // Verify intermediate nodes exist
        assertNotNull(km.find("arr"));
        assertNotNull(km.find("arr["));
        assertNotNull(km.find("arr[2]"));
        assertNotNull(km.find("arr]"));
    }

    @Test
    public void testGetNextFallsBackWhenIndexInvalid() {
        KeyMap<String> km = new KeyMap<>();
        // malformed index – should be treated as a normal key
        KeyMap<String> node = km.findOrAdd("bad[xyz]");
        assertNotNull(node);
        // The whole segment is stored as a normal key (no separate brackets)
        assertNotNull(km.find("bad[xyz]"));
        assertNull(km.find("bad["));
    }
}
