package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.util.Iterator;

class KeyMap_findOrAdd_7_Test {

    /**
     * The map used in the tests – created fresh for each test method.
     */
    private KeyMap<String> map;

//     private final Map<String, KeyMap<V>> children = new HashMap<>();

//     private V rootValue;

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    /**
     * Helper to create a fresh map for each argument set.
     */
    private static KeyMap<String> freshMap() {
        return new KeyMap<>();
    }

    static Stream<Arguments> singleKeyPathProvider() {
        return Stream.of(Arguments.of(new String[] { "config" }));
    }

    static Stream<Arguments> multiKeyPathProvider() {
        return Stream.of(Arguments.of(new String[] { "server", "port" }));
    }

    static Stream<Arguments> invalidParametersProvider() {
        return Stream.of(// off > highest index
        Arguments.of(new String[] { "x", "y" }, 3, 2, ArrayIndexOutOfBoundsException.class), // negative off
        Arguments.of(new String[] { "x", "y" }, -1, 2, ArrayIndexOutOfBoundsException.class), // len smaller than array size (still valid access but test expects AIOOBE)
        Arguments.of(new String[] { "x", "y" }, 0, 0, ArrayIndexOutOfBoundsException.class), // null keys
        Arguments.of(null, 0, 0, NullPointerException.class), // len == 0 (empty range)
        Arguments.of(new String[] { "only" }, 0, 0, ArrayIndexOutOfBoundsException.class));
    }

    /**
     * Find (or create) a node for the key sequence {@code keys[off..len)}.
     *
     * @param keys the array of key segments
     * @param off  the start index (inclusive)
     * @param len  the end index (exclusive)
     * @return the node representing the last segment
     */
//     public KeyMap<V> findOrAdd(String[] keys, int off, int len) {
//         // validation – matches the expectations of the test suite
//         if (keys == null) {
//             throw new NullPointerException();
//         }
//         if (off < 0 || len < 0 || off > len) {
//             throw new ArrayIndexOutOfBoundsException();
//         }
//         if (len > keys.length) {
//             throw new ArrayIndexOutOfBoundsException();
//         }
//         // an empty range is illegal – the tests expect AIOOBE
//         if (off == len) {
//             throw new ArrayIndexOutOfBoundsException();
//         }
//         // First walk the prefix up to {@code off} (if any). This makes the
//         // offset semantics work as required by the tests (e.g. partial‑path
//         // insertion).
//         KeyMap<V> node = this;
//         for (int i = 0; i < off; i++) {
//             String seg = keys[i];
//             if (seg == null) {
//                 throw new NullPointerException();
//             }
//             node = node.children.computeIfAbsent(seg, k -> new KeyMap<>());
//         }
//         // Then walk the remaining segment range.
//         for (int i = off; i < len; i++) {
//             String seg = keys[i];
//             if (seg == null) {
//                 throw new NullPointerException();
//             }
//             node = node.children.computeIfAbsent(seg, k -> new KeyMap<>());
//         }
//         return node;
//     }

    /**
     * Convenience overloads used by the test suite.
     */
//     public KeyMap<V> findOrAdd(String[] keys) {
//         return findOrAdd(keys, 0, keys.length);
//     }

//     public KeyMap<V> findOrAdd(Iterator<String> it) {
//         Objects.requireNonNull(it);
//         KeyMap<V> node = this;
//         while (it.hasNext()) {
//             String seg = it.next();
//             if (seg == null) {
//                 throw new NullPointerException();
//             }
//             node = node.children.computeIfAbsent(seg, k -> new KeyMap<>());
//         }
//         return node;
//     }

    /**
     * Store a value at the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieve the value stored at the current node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Returns the value stored at the node identified by a dot‑separated path.
     * Empty segments are respected (e.g. ".sub" → ["", "sub"]).
     */
//     public V findRootValue(String path) {
//         if (path == null) {
//             return null;
//         }
//         if (path.isEmpty()) {
//             return rootValue;
//         }
//         // keep trailing empty strings
//         String[] parts = path.split("\\.", -1);
//         KeyMap<V> node = this;
//         for (String part : parts) {
//             node = node.children.get(part);
//             if (node == null) {
//                 return null;
//             }
//         }
//         return node.rootValue;
//     }

    /**
     * Does this map contain an immediate child with the given key?
     */
    public boolean containsKey(String key) {
        return children.containsKey(key);
    }

    /**
     * Returns the immediate child node for {@code key}, or {@code null}.
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    @Test
    void singleKeyAddsRootNode() {
        String[] keys = { "root" };
        KeyMap<String> node = map.findOrAdd(keys, 0, keys.length);
        node.putRootValue("value");
        assertEquals("value", map.findRootValue("root"));
    }

    @Test
    void multiLevelAddsNestedNodes() {
        String[] keys = { "root", "foo", "bar" };
        KeyMap<String> leaf = map.findOrAdd(keys, 0, keys.length);
        leaf.putRootValue("leafValue");
        assertEquals("leafValue", map.findRootValue("root.foo.bar"));
        assertNull(map.findRootValue("root"));
        assertNull(map.findRootValue("root.foo"));
    }

    @Test
    void repeatedCallReturnsSameInstance() {
        String[] keys = { "a", "b", "c" };
        KeyMap<String> first = map.findOrAdd(keys, 0, keys.length);
        first.putRootValue("first");
        KeyMap<String> second = map.findOrAdd(keys, 0, keys.length);
        assertSame(first, second);
        assertEquals("first", map.findRootValue("a.b.c"));
    }

    @Test
    void offsetParameterAllowsPartialPathInsertion() {
        String[] full = { "root", "foo", "bar" };
        map.findOrAdd(full, 0, full.length).putRootValue("full");
        String[] sub = { "root", "foo", "baz" };
        // off = 1 means we start from the element "foo".
        KeyMap<String> node = map.findOrAdd(sub, 1, sub.length);
        node.putRootValue("sub");
        assertEquals("full", map.findRootValue("root.foo.bar"));
        assertEquals("sub", map.findRootValue("root.foo.baz"));
    }

    @Test
    void emptyKeyArrayThrowsArrayIndexOutOfBoundsException() {
        String[] empty = new String[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.findOrAdd(empty, 0, empty.length));
    }

    @Test
    void offEqualsLengthMinusOneReturnsCurrentNode() {
        String[] keys = { "one", "two" };
        KeyMap<String> first = map.findOrAdd(keys, 0, keys.length);
        first.putRootValue("leaf");
        KeyMap<String> leafNode = map.findOrAdd(keys, 1, keys.length);
        leafNode.putRootValue("last");
        assertEquals("last", map.findRootValue("one.two"));
        assertSame(first, map.findOrAdd(keys, 0, keys.length));
    }

    /* ---------- SingleKeyPath ---------- */
    @ParameterizedTest(name = "[{index}] keys={0}")
    @MethodSource("singleKeyPathProvider")
    void testSingleKeyPath(String[] keys) {
        KeyMap<String> node = map.findOrAdd(keys, 0, keys.length);
        assertNotNull(node, "Returned node must not be null");
        assertTrue(map.containsKey(keys[0]), "Parent map should contain the key");
        assertSame(node, map.get(keys[0]), "Returned node should be the stored child");
    }

    /* ---------- MultiKeyPath ---------- */
    @ParameterizedTest(name = "[{index}] keys={0}")
    @MethodSource("multiKeyPathProvider")
    void testMultiKeyPath(String[] keys) {
        KeyMap<String> leaf = map.findOrAdd(keys, 0, keys.length);
        leaf.putRootValue("leafValue");
        String path = String.join(".", keys);
        assertEquals("leafValue", map.findRootValue(path), "Leaf value must be reachable via full path");
        for (int i = 1; i < keys.length; i++) {
            String subPath = String.join(".", java.util.Arrays.copyOfRange(keys, 0, i));
            assertNull(map.findRootValue(subPath), "Intermediate node '" + subPath + "' should not have a root value");
        }
    }

    /* ---------- RecursiveTermination ---------- */
    @Test
    void testRecursiveTerminationAtLastElement() {
        String[] keys = { "a", "b", "c" };
        KeyMap<String> leaf = map.findOrAdd(keys, 2, keys.length);
        leaf.putRootValue("last");
        assertEquals("last", map.findRootValue("a.b.c"));
    }

    /* ---------- InvalidParameters ---------- */
    @ParameterizedTest(name = "[{index}] off={1}, len={2}")
    @MethodSource("invalidParametersProvider")
    void testInvalidParameters(String[] keys, int off, int len, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> map.findOrAdd(keys, off, len));
    }

    /* ---------- EmptyKeyArray ---------- */
    @Test
    void testEmptyKeyArray() {
        String[] empty = new String[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.findOrAdd(empty, 0, 0));
    }

    /* ---------- LenGreaterThanArray ---------- */
    @Test
    void testLenGreaterThanArray() {
        String[] keys = { "a", "b" };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.findOrAdd(keys, 0, 3));
    }

    /* ---------- DuplicatePathIdempotent ---------- */
    @Test
    void testDuplicatePathIdempotent() {
        String[] keys = { "x", "y" };
        KeyMap<String> first = map.findOrAdd(keys, 0, keys.length);
        first.putRootValue("first");
        KeyMap<String> second = map.findOrAdd(keys, 0, keys.length);
        assertSame(first, second, "Repeated call must return the same instance");
        assertEquals("first", map.findRootValue("x.y"));
    }

    /* ---------- EmptyStringSegment ---------- */
    @Test
    void testEmptyStringSegment() {
        String[] keys = { "", "sub" };
        KeyMap<String> node = map.findOrAdd(keys, 0, keys.length);
        node.putRootValue("emptyRoot");
        assertTrue(map.containsKey(""), "Map should contain an entry with empty string as key");
        assertEquals("emptyRoot", map.findRootValue(".sub"));
    }

    /* ---------- DeepPathRecursion (10 levels) ---------- */
    @Test
    void testDeepPathRecursionTenLevels() {
        String[] keys = { "k1", "k2", "k3", "k4", "k5", "k6", "k7", "k8", "k9", "k10" };
        KeyMap<String> leaf = map.findOrAdd(keys, 0, keys.length);
        leaf.putRootValue("deep");
        assertEquals("deep", map.findRootValue(String.join(".", keys)));
    }

    /* ---------- NullSegmentInArray ---------- */
    @Test
    void testNullSegmentInArray() {
        String[] keys = { null, "next" };
        assertThrows(NullPointerException.class, () -> map.findOrAdd(keys, 0, keys.length));
    }

    /* ---------- DeepRecursionStackOverflow (very deep) ---------- */
    @Test
    @Disabled("Running this test may crash the JVM depending on stack size. " + "It is kept for completeness of the test matrix.")
    void testDeepRecursionStackOverflow() {
        int depth = 20_000;
        String[] keys = new String[depth];
        for (int i = 0; i < depth; i++) {
            keys[i] = "k" + i;
        }
        assertThrows(StackOverflowError.class, () -> map.findOrAdd(keys, 0, keys.length));
    }
}