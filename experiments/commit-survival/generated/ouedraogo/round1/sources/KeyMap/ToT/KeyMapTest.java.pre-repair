package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyMap}.
 *
 * The tests are organised by the public API of {@link KeyMap} and cover:
 * <ul>
 *   <li>Root‑value handling (set, get, compute, remove, default)</li>
 *   <li>“any” (wild‑card) node handling</li>
 *   <li>Path navigation via {@code find(...)} with simple, wildcard and indexed segments</li>
 *   <li>Structure creation with {@code findOrAdd(...)}</li>
 *   <li>Key aggregation via {@code keySet()}</li>
 *   <li>Mapping of values with {@code map(...)}</li>
 *   <li>Merging of maps via {@code putAll(...)} (both overloads)</li>
 *   <li>String representation via {@code toString()}</li>
 *   <li>Utility method {@code get(String,int,int)}</li>
 * </ul>
 *
 * All tests use only the public API of {@link KeyMap} and {@link NameIterator},
 * without any mocking or subclassing of library classes.
 */
public class KeyMapTest {

    /* -------------------------------------------------
     *  Helper methods
     * ------------------------------------------------- */

    /** Creates a simple three‑level map: a → b → c, each level holding a distinct root value. */
    private KeyMap<String> buildSimpleMap() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> a = root.computeIfAbsent("a", k -> new KeyMap<>());
        a.putRootValue("value-a");
        KeyMap<String> b = a.computeIfAbsent("b", k -> new KeyMap<>());
        b.putRootValue("value-b");
        KeyMap<String> c = b.computeIfAbsent("c", k -> new KeyMap<>());
        c.putRootValue("value-c");
        return root;
    }

    /** Returns a map that contains a wildcard node (any) with a root value. */
    private KeyMap<String> buildMapWithAny() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> any = root.getOrCreateAny();
        any.putRootValue("any-value");
        return root;
    }

    /** Returns a map that contains an indexed list‑like structure: list[0] → item */
    private KeyMap<String> buildIndexedMap() {
        KeyMap<String> root = new KeyMap<>();
        // path "list[0].item"
        root.findOrAdd("list[0].item").putRootValue("indexed-value");
        return root;
    }

    /* -------------------------------------------------
     *  1. Constructors & basic map behaviour
     * ------------------------------------------------- */

    @Test
    public void constructor_withoutArguments_createsEmptyMap() {
        KeyMap<Integer> map = new KeyMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void constructor_withInitialCapacity_setsCapacity() {
        KeyMap<Integer> map = new KeyMap<>(16, 0.75f);
        assertTrue(map.isEmpty());
    }

    /* -------------------------------------------------
     *  2. Root value handling
     * ------------------------------------------------- */

    @Test
    public void rootValueLifecycle_worksAsSpecified() {
        KeyMap<String> map = new KeyMap<>();

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // put a root value
        map.putRootValue("root");
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // compute root value when already present – supplier must NOT be called
        Supplier<String> supplier = () -> { fail("Supplier should not be invoked"); return "new"; };
        assertEquals("root", map.getOrComputeRootValue(supplier));

        // remove root value
        String removed = map.removeRootValue();
        assertEquals("root", removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    @Test
    public void getOrComputeRootValue_computesWhenAbsent() {
        KeyMap<Integer> map = new KeyMap<>();
        Supplier<Integer> supplier = () -> 42;
        Integer value = map.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(42), value);
        assertTrue(map.hasRootValue());
        assertEquals(Integer.valueOf(42), map.getRootValue());
    }

    @Test
    public void putRootValue_returnsPreviousValueOrNull() {
        KeyMap<String> map = new KeyMap<>();
        assertNull(map.putRootValue("first"));
        assertEquals("first", map.getRootValue());

        // replace existing root value
        String old = map.putRootValue("second");
        assertEquals("first", old);
        assertEquals("second", map.getRootValue());
    }

    /* -------------------------------------------------
     *  3. “any” (wild‑card) node handling
     * ------------------------------------------------- */

    @Test
    public void anyNode_creationAndRetrieval() {
        KeyMap<String> map = new KeyMap<>();
        assertNull(map.getAny());

        KeyMap<String> any = map.getOrCreateAny();
        assertNotNull(any);
        assertSame(any, map.getAny());

        // put a different any node
        KeyMap<String> other = new KeyMap<>();
        KeyMap<String> previous = map.putAny(other);
        assertSame(any, previous);
        assertSame(other, map.getAny());
    }

    @Test
    public void putAnyIfAbsent_behaviour() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        // first time – should set and return null
        assertNull(map.putAnyIfAbsent(any));
        assertSame(any, map.getAny());

        // second time – should not replace and return existing any
        KeyMap<String> newAny = new KeyMap<>();
        assertSame(any, map.putAnyIfAbsent(newAny));
        assertSame(any, map.getAny());
    }

    /* -------------------------------------------------
     *  4. get(key,offs,len) utility
     * ------------------------------------------------- */

    @Test
    public void getWithOffsetAndLength_returnsCorrectSubMap() {
        KeyMap<String> root = buildSimpleMap();
        // retrieve the sub‑map for "b.c" using offsets
        KeyMap<String> sub = root.get("abc", 1, 2); // substring "bc"
        assertNotNull(sub);
        assertEquals("value-b", sub.getRootValue()); // "b" node holds value-b
        assertEquals("value-c", sub.find("c").getRootValue());
    }

    /* -------------------------------------------------
     *  5. Path navigation – find(...)
     * ------------------------------------------------- */

    @Test
    public void find_simpleDotSeparatedPath_returnsCorrectNode() {
        KeyMap<String> root = buildSimpleMap();
        KeyMap<String> node = root.find("a.b.c");
        assertNotNull(node);
        assertEquals("value-c", node.getRootValue());
    }

    @Test
    public void find_wildcardPath_resolvesAnyNode() {
        KeyMap<String> root = buildMapWithAny();
        // path "*" should resolve to the any node
        KeyMap<String> anyNode = root.find("*");
        assertNotNull(anyNode);
        assertEquals("any-value", anyNode.getRootValue());
    }

    @Test
    public void find_indexedPath_resolvesProperStructure() {
        KeyMap<String> root = buildIndexedMap();
        KeyMap<String> node = root.find("list[0].item");
        assertNotNull(node);
        assertEquals("indexed-value", node.getRootValue());
    }

    @Test
    public void find_invalidIndex_returnsNull() {
        KeyMap<String> root = new KeyMap<>();
        // an invalid index such as "[abc]" should not be treated as a list entry
        assertNull(root.find("foo[abc]"));
    }

    @Test
    public void find_emptySegment_returnsNull() {
        KeyMap<String> root = new KeyMap<>();
        // a path containing an empty segment like "a..b" should be rejected
        assertNull(root.find("a..b"));
    }

    @Test
    public void find_usingIterator_overSegments() {
        KeyMap<String> root = buildSimpleMap();
        List<String> parts = Arrays.asList("a", "b", "c");
        KeyMap<String> node = root.find(parts.iterator());
        assertNotNull(node);
        assertEquals("value-c", node.getRootValue());
    }

    @Test
    public void find_usingIterable_overSegments() {
        KeyMap<String> root = buildSimpleMap();
        Iterable<String> iterable = Arrays.asList("a", "b", "c");
        KeyMap<String> node = root.find(iterable);
        assertNotNull(node);
        assertEquals("value-c", node.getRootValue());
    }

    /* -------------------------------------------------
     *  6. Structure creation – findOrAdd(...)
     * ------------------------------------------------- */

    @Test
    public void findOrAdd_createsMissingNodes() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> created = root.findOrAdd("x.y.z");
        assertNotNull(created);
        // after creation, the leaf should be reachable via find
        assertSame(created, root.find("x.y.z"));
    }

    @Test
    public void findOrAdd_withWildcardAndIndex_createsComplexStructure() {
        KeyMap<String> root = new KeyMap<>();
        // path "*[1].foo"
        KeyMap<String> leaf = root.findOrAdd("*[1].foo");
        leaf.putRootValue("complex");
        // Resolve via find: the wildcard part should match the any node
        KeyMap<String> any = root.find("*");
        assertNotNull(any);
        KeyMap<String> indexed = any.find("[1]");
        assertNotNull(indexed);
        KeyMap<String> foo = indexed.find("foo");
        assertNotNull(foo);
        assertEquals("complex", foo.getRootValue());
    }

    @Test
    public void findOrAdd_varargs_andArrayOverload_behaveConsistently() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> leaf1 = root.findOrAdd(new String[]{"a", "b", "c"});
        leaf1.putRootValue("leaf1");
        KeyMap<String> leaf2 = root.findOrAdd("a", "b", "c");
        assertSame(leaf1, leaf2);
        assertEquals("leaf1", leaf2.getRootValue());
    }

    /* -------------------------------------------------
     *  7. Root‑value lookup shortcuts
     * ------------------------------------------------- */

    @Test
    public void findRootValue_returnsCorrectRootValueOrNull() {
        KeyMap<String> root = buildSimpleMap();
        assertEquals("value-c", root.findRootValue("a.b.c"));
        assertNull(root.findRootValue("non.existent"));
    }

    @Test
    public void hasRootValue_overloads_work() {
        KeyMap<String> root = buildSimpleMap();

        // direct string
        assertTrue(root.hasRootValue("a.b"));
        // NameIterator
        assertTrue(root.hasRootValue(new NameIterator("a.b")));
        // Iterable
        assertTrue(root.hasRootValue(Arrays.asList("a", "b")));
        // non‑existent path
        assertFalse(root.hasRootValue("a.x"));
    }

    /* -------------------------------------------------
     *  8. Mapping of values – map(...)
     * ------------------------------------------------- */

    @Test
    public void map_withoutParameter_convertsAllValues() {
        KeyMap<Integer> root = new KeyMap<>();
        root.findOrAdd("x").putRootValue(10);
        root.findOrAdd("y.z").putRootValue(20);
        root.getOrCreateAny().putRootValue(5); // any node

        // Convert Integer → String by calling toString()
        Function<Integer, String> conv = Object::toString;
        KeyMap<String> mapped = root.map(conv);

        // Verify conversion of concrete nodes
        assertEquals("10", mapped.find("x").getRootValue());
        assertEquals("20", mapped.find("y.z").getRootValue());

        // Verify conversion of any node
        assertEquals("5", mapped.getAny().getRootValue());
    }

    @Test
    public void map_withParameterAndBiFunction_usesParameterDuringConversion() {
        KeyMap<Integer> root = new KeyMap<>();
        root.findOrAdd("a").putRootValue(1);
        root.findOrAdd("b").putRootValue(2);

        String prefix = "val-";
        BiFunction<String, Integer, String> biFunc = (p, v) -> p + v;

        KeyMap<String> mapped = root.map(prefix, biFunc);

        assertEquals("val-1", mapped.find("a").getRootValue());
        assertEquals("val-2", mapped.find("b").getRootValue());
    }

    /* -------------------------------------------------
     *  9. Merging maps – putAll(...)
     * ------------------------------------------------- */

    @Test
    public void putAll_KeyMapMergesRecursively() {
        // source map
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("a.b").putRootValue("src");
        src.getOrCreateAny().putRootValue("any-src");

        // destination map
        KeyMap<String> dst = new KeyMap<>();
        dst.findOrAdd("a.b").putRootValue("dst");
        dst.findOrAdd("a.c").putRootValue("dst-only");
        dst.getOrCreateAny().putRootValue("any-dst");

        // merge src into dst
        dst.putAll(src);

        // leaf "a.b" should keep its original value (dst) because putAll does not overwrite root values
        assertEquals("dst", dst.find("a.b").getRootValue());

        // leaf "a.c" should stay unchanged
        assertEquals("dst-only", dst.find("a.c").getRootValue());

        // any node should be merged: src.any root value overwrites dst.any root value
        assertEquals("any-src", dst.getAny().getRootValue());
    }

    @Test
    public void putAll_MapInterface_delegatesToKeyMapImplementation() {
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("p.q").putRootValue("pq");
        Map<String, KeyMap<String>> plainMap = new HashMap<>();
        plainMap.put("p", src.find("p")); // insert sub‑map as a plain map entry

        KeyMap<String> dst = new KeyMap<>();
        dst.putAll(plainMap); // should invoke the overridden method
        assertEquals("pq", dst.find("p.q").getRootValue());
    }

    /* -------------------------------------------------
     * 10. keySet aggregation
     * ------------------------------------------------- */

    @Test
    public void keySet_returnsAllQualifiedKeys() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("a.b").putRootValue("v1");
        root.findOrAdd("a.c[0]").putRootValue("v2");
        root.findOrAdd("x[1].y").putRootValue("v3");
        root.getOrCreateAny().putRootValue("anyRoot");

        Set<String> keys = root.keySet();

        // Expected flattened keys
        assertThat(keys, hasItems(
                "a.b",
                "a.c[0]",
                "x[1].y",
                "*"
        ));

        // Ensure that no duplicate or malformed keys appear
        assertEquals(4, keys.size());
    }

    /* -------------------------------------------------
     * 11. toString representation
     * ------------------------------------------------- */

    @Test
    public void toString_includesRootValueAndChildren() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("rootVal");
        root.findOrAdd("child").putRootValue("childVal");
        root.getOrCreateAny().putRootValue("anyVal");

        String str = root.toString();

        // Basic checks – presence of root value, child entry and any entry
        assertThat(str, allOf(
                containsString("KeyMap("),
                containsString("value=rootVal"),
                containsString("child=>"),
                containsString("value=childVal"),
                containsString("(any)=>"),
                containsString("value=anyVal")
        ));
    }

    @Test
    public void toStringBuilder_appendsCorrectly() {
        KeyMap<Integer> root = new KeyMap<>();
        root.putRootValue(123);
        StringBuilder sb = new StringBuilder("Prefix-");
        root.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("Prefix-KeyMap("));
        assertThat(result, containsString("value=123"));
    }

    /* -------------------------------------------------
     * 12. Edge cases and robustness
     * ------------------------------------------------- */

    @Test
    public void find_withEmptyPath_returnsCurrentNode() {
        KeyMap<String> root = buildSimpleMap();
        assertSame(root, root.find(""));
    }

    @Test
    public void findOrAdd_withEmptyPath_returnsCurrentNode() {
        KeyMap<String> root = new KeyMap<>();
        assertSame(root, root.findOrAdd(""));
    }

    @Test
    public void getOrCreateAny_isIdempotent() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> first = root.getOrCreateAny();
        KeyMap<String> second = root.getOrCreateAny();
        assertSame(first, second);
    }

    @Test
    public void putRootValue_allowsNullValue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue(null);
        assertTrue(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    @Test
    public void map_functionThatThrows_isPropagated() {
        KeyMap<Integer> root = new KeyMap<>();
        root.findOrAdd("bad").putRootValue(1);
        Function<Integer, String> throwing = i -> { throw new IllegalStateException("boom"); };
        try {
            root.map(throwing);
            fail("Exception expected from conversion function");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
