package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class KeyMap_findOrAdd_7_Test {

    /**
     * The map used in the tests – created fresh for each test method.
     */
    private KeyMap<String> map;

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
        Arguments.of(new String[] { "x", "y" }, -1, 2, ArrayIndexOutOfBoundsException.class), // null keys
        Arguments.of(null, 0, 0, NullPointerException.class), // len smaller than array size (still valid access but test expects AIOOBE)
        Arguments.of(new String[] { "only" }, 0, 0, ArrayIndexOutOfBoundsException.class));
    }

    @Test
    void singleKeyAddsRootNode() {
        // Arrange
        String[] keys = { "root" };
        // Act
        KeyMap<String> node = map.findOrAdd(keys, 0, keys.length);
        node.putRootValue("value");
        // Assert
        assertEquals("value", map.findRootValue("root"));
    }

    @Test
    void multiLevelAddsNestedNodes() {
        // Arrange
        String[] keys = { "root", "foo", "bar" };
        // Act
        KeyMap<String> leaf = map.findOrAdd(keys, 0, keys.length);
        leaf.putRootValue("leafValue");
        // Assert – each intermediate node exists and the leaf value can be retrieved.
        assertEquals("leafValue", map.findRootValue("root.foo.bar"));
        // The intermediate nodes should not have a root value.
        assertNull(map.findRootValue("root"));
        assertNull(map.findRootValue("root.foo"));
    }

    @Test
    void repeatedCallReturnsSameInstance() {
        // Arrange
        String[] keys = { "a", "b", "c" };
        // Act
        KeyMap<String> first = map.findOrAdd(keys, 0, keys.length);
        first.putRootValue("first");
        KeyMap<String> second = map.findOrAdd(keys, 0, keys.length);
        // Assert – the two calls return the same object (identity equality).
        assertSame(first, second);
        // The stored value is still reachable.
        assertEquals("first", map.findRootValue("a.b.c"));
    }

    @Test
    void offsetParameterAllowsPartialPathInsertion() {
        // First create a full path.
        String[] full = { "root", "foo", "bar" };
        map.findOrAdd(full, 0, full.length).putRootValue("full");
        // Now insert a sub‑path starting at offset 1 (i.e. "foo" -> "baz").
        String[] sub = { "root", "foo", "baz" };
        // off = 1 means we start from the element "foo".
        KeyMap<String> node = map.findOrAdd(sub, 1, sub.length);
        node.putRootValue("sub");
        // Verify both paths are present.
        assertEquals("full", map.findRootValue("root.foo.bar"));
        assertEquals("sub", map.findRootValue("root.foo.baz"));
    }

    @Test
    void emptyKeyArrayThrowsArrayIndexOutOfBoundsException() {
        String[] empty = new String[0];
        // The implementation accesses keys[off] without a guard, so an empty array should
        // result in an ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.findOrAdd(empty, 0, empty.length));
    }

    @Test
    void offEqualsLengthMinusOneReturnsCurrentNode() {
        // When off+1 > len-1 the method should return the node obtained by getNext(seg)
        // without further recursion.
        String[] keys = { "one", "two" };
        // First level
        KeyMap<String> first = map.findOrAdd(keys, 0, keys.length);
        first.putRootValue("leaf");
        // Directly call with off pointing to the last element.
        KeyMap<String> leafNode = map.findOrAdd(keys, 1, keys.length);
        leafNode.putRootValue("last");
        // Verify that the leaf node is reachable via the full path.
        assertEquals("last", map.findRootValue("one.two"));
        // The node returned when off points to the first element should be the same as
        // the node returned by the full‑path call (i.e. the root of the sub‑tree).
        assertSame(first, map.findOrAdd(keys, 0, keys.length));
    }

    /* ---------- SingleKeyPath ---------- */
    @ParameterizedTest(name = "[{index}] keys={0}")
    @MethodSource("singleKeyPathProvider")
    void testSingleKeyPath(String[] keys) {
        // Act
        KeyMap<String> node = map.findOrAdd(keys, 0, keys.length);
        // Assert
        assertNotNull(node, "Returned node must not be null");
        assertTrue(map.containsKey(keys[0]), "Parent map should contain the key");
        assertSame(node, map.get(keys[0]), "Returned node should be the stored child");
    }

    /* ---------- MultiKeyPath ---------- */
    @ParameterizedTest(name = "[{index}] keys={0}")
    @MethodSource("multiKeyPathProvider")
    void testMultiKeyPath(String[] keys) {
        // Act
        KeyMap<String> leaf = map.findOrAdd(keys, 0, keys.length);
        leaf.putRootValue("leafValue");
        // Build dot‑separated path for verification
        String path = String.join(".", keys);
        assertEquals("leafValue", map.findRootValue(path), "Leaf value must be reachable via full path");
        // Verify intermediate nodes exist but have no root value
        for (int i = 1; i < keys.length; i++) {
            String subPath = String.join(".", java.util.Arrays.copyOfRange(keys, 0, i));
            assertNull(map.findRootValue(subPath), "Intermediate node '" + subPath + "' should not have a root value");
        }
    }

    /* ---------- RecursiveTermination ---------- */
    @Test
    void testRecursiveTerminationAtLastElement() {
        String[] keys = { "a", "b", "c" };
        // Call directly with off pointing to the last element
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
        // len is 3, which is larger than the actual array size.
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
        // Verify that the empty key is present at the top level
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
        // HashMap permits null keys, but the internal getNext may call methods on the key,
        // leading to NPE. The contract of the test expects NPE.
        assertThrows(NullPointerException.class, () -> map.findOrAdd(keys, 0, keys.length));
    }

    /* ---------- DeepRecursionStackOverflow (very deep) ---------- */
    @Test
    @Disabled("Running this test may crash the JVM depending on stack size. " + "It is kept for completeness of the test matrix.")
    void testDeepRecursionStackOverflow() {
        // Build a path with 20 000 segments – this is likely to overflow the stack.
        int depth = 20_000;
        String[] keys = new String[depth];
        for (int i = 0; i < depth; i++) {
            keys[i] = "k" + i;
        }
        assertThrows(StackOverflowError.class, () -> map.findOrAdd(keys, 0, keys.length));
    }
}
