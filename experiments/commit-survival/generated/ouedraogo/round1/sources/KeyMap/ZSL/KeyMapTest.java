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
     * Helper methods
     * ------------------------------------------------- */

    private KeyMap<Integer> buildSampleMap() {
        KeyMap<Integer> root = new KeyMap<>();
        // a.b = 1
        root.findOrAdd("a").findOrAdd("b").putRootValue(1);
        // a.c = 2
        root.findOrAdd("a").findOrAdd("c").putRootValue(2);
        // list[0] = 3
        root.findOrAdd("list[0]").putRootValue(3);
        // list[*] = 4 (any index)
        root.findOrAdd("list[*]").putRootValue(4);
        // any child for wildcard at top level
        root.getOrCreateAny().putRootValue(99);
        return root;
    }

    /* -------------------------------------------------
     * Tests for root value handling
     * ------------------------------------------------- */

    @Test
    public void testRootValueBasicOperations() {
        KeyMap<String> map = new KeyMap<>();
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());

        // putRootValue returns previous (null if none)
        assertNull(map.putRootValue("root"));
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // getRootValueOrDefault works
        assertEquals("root", map.getRootValueOrDefault("default"));
        map.removeRootValue();
        assertFalse(map.hasRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // getOrComputeRootValue lazily creates value
        Supplier<String> supplier = () -> "computed";
        assertEquals("computed", map.getOrComputeRootValue(supplier));
        assertTrue(map.hasRootValue());
        assertEquals("computed", map.getRootValue());
    }

    /* -------------------------------------------------
     * Tests for the wildcard (any) handling
     * ------------------------------------------------- */

    @Test
    public void testAnyNodeOperations() {
        KeyMap<Integer> map = new KeyMap<>();
        assertNull(map.getAny());

        // getOrCreateAny creates the node lazily
        KeyMap<Integer> any1 = map.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, map.getAny());

        // putAny replaces the any node and returns old
        KeyMap<Integer> replacement = new KeyMap<>();
        replacement.putRootValue(42);
        KeyMap<Integer> old = map.putAny(replacement);
        assertSame(any1, old);
        assertSame(replacement, map.getAny());

        // putAnyIfAbsent does not replace existing any
        KeyMap<Integer> another = new KeyMap<>();
        another.putRootValue(100);
        assertSame(replacement, map.putAnyIfAbsent(another));
        assertEquals(Integer.valueOf(42), map.getAny().getRootValue());
    }

    /* -------------------------------------------------
     * Tests for find / findOrAdd with simple and indexed keys
     * ------------------------------------------------- */

    @Test
    public void testFindAndFindOrAddSimplePath() {
        KeyMap<Integer> root = buildSampleMap();

        // Simple path a.b should exist and hold value 1
        KeyMap<Integer> node = root.find("a.b");
        assertNotNull(node);
        assertEquals(Integer.valueOf(1), node.getRootValue());

        // Path that does not exist returns null
        assertNull(root.find("a.x"));

        // findOrAdd creates missing nodes
        KeyMap<Integer> created = root.findOrAdd("a.x");
        assertNotNull(created);
        created.putRootValue(55);
        assertEquals(Integer.valueOf(55), root.find("a.x").getRootValue());
    }

    @Test
    public void testFindWithBracketNotation() {
        KeyMap<Integer> root = buildSampleMap();

        // Direct index
        KeyMap<Integer> idx0 = root.find("list[0]");
        assertNotNull(idx0);
        assertEquals(Integer.valueOf(3), idx0.getRootValue());

        // Wildcard index
        KeyMap<Integer> anyIdx = root.find("list[*]");
        assertNotNull(anyIdx);
        assertEquals(Integer.valueOf(4), anyIdx.getRootValue());

        // Non‑existent index returns null
        assertNull(root.find("list[5]"));
    }

    @Test
    public void testFindRootValueAndHasRootValue() {
        KeyMap<Integer> root = buildSampleMap();

        assertEquals(Integer.valueOf(1), root.findRootValue("a.b"));
        assertTrue(root.hasRootValue("a.c"));
        assertFalse(root.hasRootValue("a.d"));
        assertNull(root.findRootValue("a.d"));
    }

    @Test
    public void testFindUsingIteratorAndIterable() {
        KeyMap<Integer> root = buildSampleMap();

        // Using an explicit iterator of segments
        List<String> segs = Arrays.asList("a", "c");
        assertEquals(Integer.valueOf(2), root.find(segs.iterator()).getRootValue());

        // Using an iterable (for‑each style)
        assertEquals(Integer.valueOf(3), root.find((Iterable<String>) () -> Arrays.asList("list", "[0]").iterator()).getRootValue());
    }

    /* -------------------------------------------------
     * Tests for map() transformation functionality
     * ------------------------------------------------- */

    @Test
    public void testMapTransformationWithBiFunction() {
        KeyMap<Integer> original = buildSampleMap();

        BiFunction<String, Integer, String> conv = (prefix, val) -> prefix + "-" + val;
        KeyMap<String> transformed = original.map("pfx", conv);

        // Verify transformation of root values
        assertEquals("pfx-1", transformed.find("a.b").getRootValue());
        assertEquals("pfx-2", transformed.find("a.c").getRootValue());
        assertEquals("pfx-3", transformed.find("list[0]").getRootValue());
        assertEquals("pfx-4", transformed.find("list[*]").getRootValue());
        // any node should also be transformed
        assertEquals("pfx-99", transformed.getAny().getRootValue());
    }

    @Test
    public void testMapTransformationWithFunction() {
        KeyMap<Integer> original = buildSampleMap();

        Function<Integer, String> conv = Object::toString;
        KeyMap<String> transformed = original.map(conv);

        assertEquals("1", transformed.find("a.b").getRootValue());
        assertEquals("2", transformed.find("a.c").getRootValue());
        assertEquals("3", transformed.find("list[0]").getRootValue());
        assertEquals("4", transformed.find("list[*]").getRootValue());
        assertEquals("99", transformed.getAny().getRootValue());
    }

    /* -------------------------------------------------
     * Tests for putAll merging behaviour
     * ------------------------------------------------- */

    @Test
    public void testPutAllMergesNestedMapsAndAnyNode() {
        KeyMap<Integer> map1 = new KeyMap<>();
        map1.findOrAdd("x.y").putRootValue(10);
        map1.getOrCreateAny().putRootValue(1);

        KeyMap<Integer> map2 = new KeyMap<>();
        map2.findOrAdd("x.z").putRootValue(20);
        map2.getOrCreateAny().putRootValue(2); // should not overwrite map1's any

        map1.putAll(map2);

        // Existing node from map1 remains
        assertEquals(Integer.valueOf(10), map1.find("x.y").getRootValue());
        // New node from map2 is added
        assertEquals(Integer.valueOf(20), map1.find("x.z").getRootValue());
        // Any node retains original value (first map wins)
        assertEquals(Integer.valueOf(1), map1.getAny().getRootValue());
    }

    @Test
    public void testPutAllWithStandardMapFallback() {
        Map<String, KeyMap<Integer>> stdMap = new HashMap<>();
        KeyMap<Integer> sub = new KeyMap<>();
        sub.putRootValue(777);
        stdMap.put("standalone", sub);

        KeyMap<Integer> target = new KeyMap<>();
        target.putAll(stdMap);

        assertEquals(Integer.valueOf(777), target.find("standalone").getRootValue());
    }

    /* -------------------------------------------------
     * Tests for keySet generation (dot and bracket expansion)
     * ------------------------------------------------- */

    @Test
    public void testKeySetGeneratesFullPaths() {
        KeyMap<Integer> root = new KeyMap<>();
        root.findOrAdd("a.b.c").putRootValue(1);
        root.findOrAdd("list[0]").putRootValue(2);
        root.findOrAdd("list[*]").putRootValue(3);
        root.getOrCreateAny().putRootValue(99);

        Set<String> keys = root.keySet();

        // Expected keys
        Set<String> expected = new HashSet<>(Arrays.asList(
                "a.b.c",          // leaf with value
                "list[0]",        // indexed leaf
                "list[*]",        // wildcard leaf
                "(any)"           // any node represented via its own keySet handling (no root value at top)
        ));

        // The any node is represented as a key with no dot; we check that at least the above are present
        for (String exp : expected) {
            assertTrue("Missing expected key: " + exp, keys.contains(exp));
        }
    }

    /* -------------------------------------------------
     * Tests for toString representation
     * ------------------------------------------------- */

    @Test
    public void testToStringContainsStructureAndValues() {
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(5);
        map.findOrAdd("alpha").putRootValue(10);
        map.findOrAdd("beta[0]").putRootValue(20);
        map.getOrCreateAny().putRootValue(99);

        String s = map.toString();

        // Basic sanity checks – the string should mention root value and child keys
        assertTrue(s.startsWith("KeyMap("));
        assertTrue(s.contains("value=5"));
        assertTrue(s.contains("alpha=>"));
        assertTrue(s.contains("beta[0]=>"));
        assertTrue(s.contains("(any)=>"));
        assertTrue(s.endsWith("}"));
    }

    /* -------------------------------------------------
     * Additional edge cases
     * ------------------------------------------------- */

    @Test
    public void testFindOrAddWithComplexBracketExpressions() {
        KeyMap<Integer> root = new KeyMap<>();

        // Path with nested brackets: list[myKey][sub]
        KeyMap<Integer> node = root.findOrAdd("list[myKey][sub]");
        node.putRootValue(123);

        // Verify that each level exists and holds the correct value at the leaf
        assertNotNull(root.find("list"));
        assertNotNull(root.find("list[myKey]"));
        assertEquals(Integer.valueOf(123), root.find("list[myKey][sub]").getRootValue());
    }

    @Test
    public void testGetOrCreateAnyCreatesSeparateInstances() {
        KeyMap<Integer> parent = new KeyMap<>();
        KeyMap<Integer> child = parent.findOrAdd("*"); // using wildcard segment

        assertNotNull(child);
        assertSame(parent.getAny(), child);
        // The any node should be distinct from any children created via other paths
        KeyMap<Integer> otherAny = new KeyMap<>();
        parent.putAny(otherAny);
        assertSame(otherAny, parent.getAny());
        assertNotSame(child, otherAny);
    }

    @Test
    public void testFindReturnsNullWhenSegmentIsEmpty() {
        KeyMap<Integer> root = new KeyMap<>();
        // Empty segment between dots e.g., "a..b"
        assertNull(root.find("a..b"));
    }

    @Test
    public void testFindOrAddDoesNotThrowWhenSegmentIsEmpty() {
        KeyMap<Integer> root = new KeyMap<>();
        // Should simply return the current node when encountering an empty segment
        KeyMap<Integer> result = root.findOrAdd("a..b");
        // The result should be the leaf for "b"
        assertNotNull(result);
    }
}
