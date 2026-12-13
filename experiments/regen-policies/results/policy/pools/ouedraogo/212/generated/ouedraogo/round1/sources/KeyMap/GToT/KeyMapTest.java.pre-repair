package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.*;
import java.util.function.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMapTest {

    /* --------------------------------------------------------------
     * Helper methods
     * -------------------------------------------------------------- */
    private KeyMap<String> buildSimpleMap() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> a = root.computeIfAbsent("a", k -> new KeyMap<>());
        a.putRootValue("valA");
        KeyMap<String> b = root.computeIfAbsent("b", k -> new KeyMap<>());
        b.putRootValue("valB");
        return root;
    }

    /* --------------------------------------------------------------
     * 1. Constructors & basic state
     * -------------------------------------------------------------- */
    @Test
    public void testConstructorsCreateEmptyMap() {
        KeyMap<String> km1 = new KeyMap<>();
        KeyMap<String> km2 = new KeyMap<>(10);
        KeyMap<String> km3 = new KeyMap<>(10, 0.75f);

        assertTrue(km1.isEmpty());
        assertTrue(km2.isEmpty());
        assertTrue(km3.isEmpty());

        assertFalse(km1.hasRootValue());
        assertNull(km1.getRootValue());
    }

    /* --------------------------------------------------------------
     * 2. get(String,offs,len) – normal & edge cases
     * -------------------------------------------------------------- */
    @Test
    public void testGetWithOffsets() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("foo", k -> new KeyMap<>()).putRootValue("bar");

        KeyMap<String> child = root.get("foobar", 0, 3); // "foo"
        assertNotNull(child);
        assertEquals("bar", child.getRootValue());
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testGetWithInvalidOffsets() {
        KeyMap<String> root = new KeyMap<>();
        root.get("abc", -1, 2); // should throw
    }

    /* --------------------------------------------------------------
     * 3. any‑node handling
     * -------------------------------------------------------------- */
    @Test
    public void testAnyNodeLifecycle() {
        KeyMap<String> root = new KeyMap<>();

        // initially null
        assertNull(root.getAny());

        // create via getOrCreateAny()
        KeyMap<String> any1 = root.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, root.getAny());

        // replace with putAny()
        KeyMap<String> any2 = new KeyMap<>();
        KeyMap<String> old = root.putAny(any2);
        assertSame(any1, old);
        assertSame(any2, root.getAny());

        // putAnyIfAbsent – should NOT replace existing any
        KeyMap<String> another = new KeyMap<>();
        assertSame(any2, root.putAnyIfAbsent(another));
        assertSame(any2, root.getAny());

        // putAnyIfAbsent when any is null
        root.putAny(null);
        assertNull(root.putAnyIfAbsent(another));
        assertSame(another, root.getAny());
    }

    /* --------------------------------------------------------------
     * 4. Root‑value API
     * -------------------------------------------------------------- */
    @Test
    public void testRootValueBasicOperations() {
        KeyMap<String> km = new KeyMap<>();

        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
        assertEquals("def", km.getRootValueOrDefault("def"));

        // putRootValue
        assertNull(km.putRootValue("root"));
        assertTrue(km.hasRootValue());
        assertEquals("root", km.getRootValue());

        // replace root value
        assertEquals("root", km.putRootValue("newRoot"));
        assertEquals("newRoot", km.getRootValue());

        // removeRootValue
        assertEquals("newRoot", km.removeRootValue());
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
    }

    @Test
    public void testGetOrComputeRootValue() {
        KeyMap<String> km = new KeyMap<>();

        Supplier<String> sup = Mockito.mock(Supplier.class);
        Mockito.when(sup.get()).thenReturn("computed");

        // first call computes
        assertEquals("computed", km.getOrComputeRootValue(sup));
        Mockito.verify(sup, Mockito.times(1)).get();

        // second call returns cached value, supplier not invoked again
        assertEquals("computed", km.getOrComputeRootValue(sup));
        Mockito.verifyNoMoreInteractions(sup);
    }

    @Test
    public void testGetOrComputeRootValueWithNullSupplierResult() {
        KeyMap<String> km = new KeyMap<>();
        km.getOrComputeRootValue(() -> null);
        assertTrue(km.hasRootValue()); // null is a legitimate value
        assertNull(km.getRootValue());
    }

    /* --------------------------------------------------------------
     * 5. find() family – simple path
     * -------------------------------------------------------------- */
    @Test
    public void testFindByStringPath() {
        KeyMap<String> root = buildSimpleMap();
        KeyMap<String> node = root.find("a");
        assertNotNull(node);
        assertEquals("valA", node.getRootValue());
    }

    @Test
    public void testFindByNameIterator() {
        KeyMap<String> root = buildSimpleMap();
        NameIterator ni = new NameIterator("b");
        KeyMap<String> node = root.find(ni);
        assertNotNull(node);
        assertEquals("valB", node.getRootValue());
    }

    @Test
    public void testFindByIteratorAndIterable() {
        KeyMap<String> root = buildSimpleMap();

        List<String> segments = Arrays.asList("a");
        assertEquals("valA", root.find(segments.iterator()).getRootValue());
        assertEquals("valA", root.find(segments).getRootValue());
    }

    @Test
    public void testFindWildcardAndIndexSegments() {
        KeyMap<String> root = new KeyMap<>();

        // any node
        root.getOrCreateAny().putRootValue("anyRoot");

        // indexed node: list[2]
        KeyMap<String> list = root.computeIfAbsent("list", k -> new KeyMap<>());
        list.computeIfAbsent("[", k -> new KeyMap<>())
            .computeIfAbsent("2", k -> new KeyMap<>())
            .computeIfAbsent("]", k -> new KeyMap<>())
            .putRootValue("idx2");

        // wildcard index list[*]
        list.computeIfAbsent("[", k -> new KeyMap<>())
            .computeIfAbsent("*", k -> new KeyMap<>())
            .computeIfAbsent("]", k -> new KeyMap<>())
            .putRootValue("wildIdx");

        // wildcard segment *
        root.getOrCreateAny().putRootValue("anySegment");

        // Resolve "list[2]"
        assertEquals("idx2", root.find("list[2]").getRootValue());

        // Resolve "list[*]"
        assertEquals("wildIdx", root.find("list[*]").getRootValue());

        // Resolve "*" (any)
        assertEquals("anyRoot", root.find("*").getRootValue());
    }

    @Test
    public void testFindWithEmptySegmentReturnsNull() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("", k -> new KeyMap<>()).putRootValue("empty");
        assertNull(root.find(""));
    }

    /* --------------------------------------------------------------
     * 6. findOrAdd() – creation of missing nodes
     * -------------------------------------------------------------- */
    @Test
    public void testFindOrAddCreatesMissingStructure() {
        KeyMap<String> root = new KeyMap<>();

        // Path does not exist yet
        KeyMap<String> created = root.findOrAdd("x.y.z");
        assertNotNull(created);
        // After creation, the nodes should be reachable via find()
        assertEquals(created, root.find("x.y.z"));
        // The deepest node has no root value yet
        assertFalse(created.hasRootValue());
    }

    @Test
    public void testFindOrAddWithNameIteratorAndVarargs() {
        KeyMap<String> root = new KeyMap<>();

        NameIterator ni = new NameIterator("p.q");
        KeyMap<String> node = root.findOrAdd(ni);
        assertNotNull(node);
        assertEquals(node, root.find("p.q"));

        // var‑args version
        KeyMap<String> node2 = root.findOrAdd("a", "b", "c");
        assertNotNull(node2);
        assertEquals(node2, root.find("a.b.c"));
    }

    @Test
    public void testFindOrAddWithIndexedSegment() {
        KeyMap<String> root = new KeyMap<>();

        // The method should create the full "[index]" hierarchy
        KeyMap<String> leaf = root.findOrAdd("arr[5]");
        assertNotNull(leaf);
        // Verify the internal structure exists
        KeyMap<String> inner = root.find("arr[5]");
        assertSame(leaf, inner);
    }

    /* --------------------------------------------------------------
     * 7. findRootValue / hasRootValue (path based)
     * -------------------------------------------------------------- */
    @Test
    public void testFindRootValueAndHasRootValue() {
        KeyMap<String> root = buildSimpleMap();

        assertEquals("valA", root.findRootValue("a"));
        assertTrue(root.hasRootValue("a"));
        assertFalse(root.hasRootValue("nonexistent"));
        assertNull(root.findRootValue("nonexistent"));
    }

    @Test
    public void testHasRootValueWithNameIteratorAndIterable() {
        KeyMap<String> root = buildSimpleMap();

        NameIterator ni = new NameIterator("b");
        assertTrue(root.hasRootValue(ni));

        List<String> list = Collections.singletonList("b");
        assertTrue(root.hasRootValue(list));
    }

    /* --------------------------------------------------------------
     * 8. map() – conversion of values
     * -------------------------------------------------------------- */
    @Test
    public void testMapWithFunction() {
        KeyMap<Integer> src = new KeyMap<>();
        src.computeIfAbsent("one", k -> new KeyMap<>()).putRootValue(1);
        src.computeIfAbsent("two", k -> new KeyMap<>()).putRootValue(2);

        // Convert Integer → String
        KeyMap<String> dst = src.map(Object::toString);

        assertEquals("1", dst.find("one").getRootValue());
        assertEquals("2", dst.find("two").getRootValue());
    }

    @Test
    public void testMapWithBiFunctionAndParam() {
        KeyMap<Integer> src = new KeyMap<>();
        src.computeIfAbsent("num", k -> new KeyMap<>()).putRootValue(10);

        String prefix = "val-";
        KeyMap<String> dst = src.map(prefix, (p, v) -> p + v);

        assertEquals("val-10", dst.find("num").getRootValue());
    }

    @Test(expected = RuntimeException.class)
    public void testMapPropagationOfException() {
        KeyMap<Integer> src = new KeyMap<>();
        src.computeIfAbsent("bad", k -> new KeyMap<>()).putRootValue(0);

        // conversion throws
        src.map(v -> {
            throw new RuntimeException("boom");
        });
    }

    /* --------------------------------------------------------------
     * 9. putAll(KeyMap) – merging
     * -------------------------------------------------------------- */
    @Test
    public void testPutAllMergesNestedMaps() {
        KeyMap<String> dst = new KeyMap<>();
        dst.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("dstCommon");
        dst.computeIfAbsent("onlyDst", k -> new KeyMap<>()).putRootValue("onlyDst");

        KeyMap<String> src = new KeyMap<>();
        src.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("srcCommon");
        src.computeIfAbsent("onlySrc", k -> new KeyMap<>()).putRootValue("onlySrc");

        // also set an any node in src
        src.getOrCreateAny().putRootValue("anySrc");

        dst.putAll(src);

        // Values from src overwrite existing ones
        assertEquals("srcCommon", dst.find("common").getRootValue());

        // Nodes unique to each side are preserved
        assertEquals("onlyDst", dst.find("onlyDst").getRootValue());
        assertEquals("onlySrc", dst.find("onlySrc").getRootValue());

        // any node is merged
        assertEquals("anySrc", dst.getAny().getRootValue());
    }

    @Test
    public void testPutAllWithPlainMapFallsBackToHashMapImplementation() {
        KeyMap<String> km = new KeyMap<>();
        Map<String, KeyMap<String>> plain = new HashMap<>();
        plain.put("x", new KeyMap<>());
        km.putAll(plain);
        assertNotNull(km.get("x"));
    }

    /* --------------------------------------------------------------
     * 10. keySet() – flattened view
     * -------------------------------------------------------------- */
    @Test
    public void testKeySetFlattensNestedKeys() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("val");

        // also an indexed child: list[0]
        KeyMap<String> list = root.computeIfAbsent("list", k -> new KeyMap<>());
        list.computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("idx0");

        Set<String> keys = root.keySet();

        // Expect flattened dot‑notation and index notation
        assertThat(keys, hasItems("a.b", "list[0]"));
    }

    @Test
    public void testKeySetHandlesSpecialBracketKeys() {
        KeyMap<String> root = new KeyMap<>();
        // key ending with '['
        root.computeIfAbsent("prefix[", k -> new KeyMap<>())
                .computeIfAbsent("inner", k -> new KeyMap<>())
                .putRootValue("val");

        Set<String> keys = root.keySet();
        // Since parent ends with '[', concatenation should be without an extra dot
        assertThat(keys, hasItem("prefix[inner"));
    }

    /* --------------------------------------------------------------
     * 11. toString() – textual representation
     * -------------------------------------------------------------- */
    @Test
    public void testToStringEmptyMap() {
        KeyMap<String> km = new KeyMap<>();
        assertEquals("KeyMap(no value) {}", km.toString());
    }

    @Test
    public void testToStringWithChildrenAndAny() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("A");
        root.getOrCreateAny().putRootValue("ANY");

        String s = root.toString();
        assertThat(s, containsString("KeyMap(value=ANY)"));
        assertThat(s, containsString("a=>"));
    }
}
