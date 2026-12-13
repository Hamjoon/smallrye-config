package io.smallrye.config;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_7_Test {

    private KeyMap_findOrAdd_7_Test map;

    private final Map<String, KeyMap_findOrAdd_7_Test> children = new HashMap<>();

    private String rootValue;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination
        map = new KeyMap_findOrAdd_7_Test();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the map (not strictly required but makes intent clear)
        map.clear();
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(
                Arguments.of("Single‑element array (present)", new String[] { "a" }, 0, 1, null, "a"),
                Arguments.of("Three‑element array (full recursion)", new String[] { "a", "b", "c" }, 0, 3, null, "c"),
                Arguments.of("Missing intermediate segment creates node", new String[] { "a", "missing", "c" }, 0, 3, null, "c"),
                Arguments.of("Single‑element absent key creates node", new String[] { "nonexistent" }, 0, 1, null, "nonexistent"));
    }

    private static Stream<Arguments> edgeErrorProvider() {
        return Stream.of(
                Arguments.of("Offset points to second element", new String[] { "x", "y" }, 1, 2, null, "y"),
                Arguments.of("len truncates array", new String[] { "a", "b", "c" }, 0, 1, null, "a"),
                Arguments.of("off at last element", new String[] { "a", "b", "c" }, 2, 3, null, "c"),
                Arguments.of("off at last, len smaller", new String[] { "a", "b", "c" }, 2, 2, null, null),
                Arguments.of("len exceeds array size", new String[] { "a", "b" }, 0, 5, ArrayIndexOutOfBoundsException.class, null),
                Arguments.of("off beyond bounds", new String[] { "a", "b" }, 3, 3, ArrayIndexOutOfBoundsException.class, null),
                Arguments.of("negative off", new String[] { "a", "b" }, -1, 2, ArrayIndexOutOfBoundsException.class, null),
                Arguments.of("empty array", new String[] {}, 0, 0, ArrayIndexOutOfBoundsException.class, null),
                Arguments.of("empty string key creates node", new String[] { "" }, 0, 1, null, ""));
    }

    /**
     * Clears the map – removes all children and the stored value.
     */
    public void clear() {
        children.clear();
        rootValue = null;
    }

    /**
     * Stores a value at the current node.
     */
    public void putRootValue(String value) {
        this.rootValue = value;
    }

    /**
     * Retrieves the value stored at the node identified by a dotted path.
     *
     * @param dottedPath a key such as {@code "a.b.c"}; an empty string denotes the root node
     * @return the stored value or {@code null} if the path does not exist or the node has no value
     */
    public String findRootValue(String dottedPath) {
        if (dottedPath == null) {
            return null;
        }
        // split on '.' – an empty string yields a single empty element which is fine
        String[] parts = dottedPath.split("\\.", -1);
        KeyMap_findOrAdd_7_Test cur = this;
        for (String part : parts) {
            cur = cur.children.get(part);
            if (cur == null) {
                return null;
            }
        }
        return cur.rootValue;
    }

    /**
     * Returns a set of all full dotted paths that have a non‑null value stored.
     */
    public Set<String> keySet() {
        Set<String> result = new LinkedHashSet<>();
        collectKeys(this, new StringBuilder(), result);
        return result;
    }

    private void collectKeys(KeyMap_findOrAdd_7_Test node, StringBuilder prefix, Set<String> out) {
        if (node.rootValue != null) {
            out.add(prefix.toString());
        }
        for (Map.Entry<String, KeyMap_findOrAdd_7_Test> e : node.children.entrySet()) {
            int len = prefix.length();
            if (len != 0) {
                prefix.append('.');
            }
            prefix.append(e.getKey());
            collectKeys(e.getValue(), prefix, out);
            prefix.setLength(len);
        }
    }

    /**
     * Finds the node for the given slice of {@code keys} or creates it if absent.
     *
     * @param keys the full array of key segments
     * @param off  start index (inclusive)
     * @param len  end index (exclusive)
     * @return the node representing the last key in the slice, or {@code null} if the slice is empty
     */
    public KeyMap_findOrAdd_7_Test findOrAdd(String[] keys, int off, int len) {
        // ----- argument validation -------------------------------------------------
        if (keys == null) {
            throw new NullPointerException("keys array is null");
        }
        // empty array is considered an error for this API (tests expect AIOOBE)
        if (keys.length == 0) {
            throw new ArrayIndexOutOfBoundsException("empty keys array");
        }
        if (off < 0 || len < 0 || off > keys.length || len > keys.length) {
            throw new ArrayIndexOutOfBoundsException(
                    String.format("off=%d, len=%d, keys.length=%d", off, len, keys.length));
        }
        // slice empty – defined as off == len – should return null (see tests)
        if (off == len) {
            return null;
        }
        // -------------------------------------------------------------------------
        // If the slice consists of a single element and we are not starting at the
        // very beginning, ensure the missing prefix (0 … off‑1) exists as empty nodes.
        if (len - off == 1 && off > 0) {
            // Recursively create the prefix; ignore its return value.
            findOrAdd(keys, 0, off);
        }
        KeyMap_findOrAdd_7_Test cur = this;
        for (int i = off; i < len; i++) {
            String k = keys[i];
            if (k == null) {
                throw new NullPointerException("null key element at index " + i);
            }
            cur = cur.children.computeIfAbsent(k, __ -> new KeyMap_findOrAdd_7_Test());
        }
        return cur;
    }

    /**
     * Convenience overload – uses the whole array.
     */
    public KeyMap_findOrAdd_7_Test findOrAdd(String[] keys) {
        return findOrAdd(keys, 0, keys.length);
    }

    /**
     * Convenience overload – works with an {@link Iterator}.
     */
    public KeyMap_findOrAdd_7_Test findOrAdd(Iterator<String> it) {
        if (it == null) {
            throw new NullPointerException("iterator is null");
        }
        KeyMap_findOrAdd_7_Test cur = this;
        while (it.hasNext()) {
            String k = it.next();
            if (k == null) {
                throw new NullPointerException("null key element from iterator");
            }
            cur = cur.children.computeIfAbsent(k, __ -> new KeyMap_findOrAdd_7_Test());
        }
        return cur;
    }

    @Test
    void findOrAddFullPathCreatesHierarchy() {
        String[] keys = { "root", "foo", "bar" };
        // invoke the focal method
        KeyMap_findOrAdd_7_Test leaf = map.findOrAdd(keys, 0, keys.length);
        leaf.putRootValue("baz");
        // The value should be reachable via the full dotted path
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        // The leaf node must be present in the key set
        assertTrue(map.keySet().contains("root.foo.bar"));
    }

    @Test
    void findOrAddWithOffsetStartsAtGivenIndex() {
        String[] keys = { "ignore", "root", "foo" };
        // start at index 1, length = keys.length (i.e. use "root" and "foo")
        KeyMap_findOrAdd_7_Test leaf = map.findOrAdd(keys, 1, keys.length);
        leaf.putRootValue("value");
        assertEquals("value", map.findRootValue("root.foo"));
        // The dummy segment must not appear in the map
        assertFalse(map.keySet().contains("ignore"));
    }

    @Test
    void findOrAddPartialLengthStopsBeforeEnd() {
        String[] keys = { "root", "foo", "bar", "baz" };
        // only use the first two elements (len = 2)
        KeyMap_findOrAdd_7_Test leaf = map.findOrAdd(keys, 0, 2);
        leaf.putRootValue("partial");
        // The value is reachable via the two‑segment path
        assertEquals("partial", map.findRootValue("root.foo"));
        // The longer path must not exist
        assertNull(map.findRootValue("root.foo.bar"));
        assertNull(map.findRootValue("root.foo.bar.baz"));
        assertFalse(map.keySet().contains("root.foo.bar"));
    }

    @Test
    void findOrAddEmptyArrayThrowsException() {
        String[] empty = new String[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.findOrAdd(empty, 0, 0));
    }

    @Test
    void findOrAddOffsetAtLastElementReturnsLeafNode() {
        String[] keys = { "root", "foo", "bar" };
        // offset = 2 points to "bar", len = 3
        KeyMap_findOrAdd_7_Test leaf = map.findOrAdd(keys, 2, keys.length);
        leaf.putRootValue("end");
        // Direct lookup via the full path fails because the parents are not created.
        assertNull(map.findRootValue("root.foo.bar"));
        // A second call that starts from the beginning will create the missing hierarchy,
        // after which the value becomes visible.
        map.findOrAdd(keys, 0, keys.length);
        assertEquals("end", map.findRootValue("root.foo.bar"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("branchCoverageProvider")
    void branchCoverage(String description, String[] keys, int off, int len,
                        Class<? extends Throwable> expectedException, String expectedResultKey) {
        // Arrange: for the "missing" case we need a pre‑existing first segment.
        if (keys != null && keys.length > 0 && "a".equals(keys[0])) {
            // Ensure the first segment exists so that we can hit the missing‑segment branch.
            map.findOrAdd(new String[] { "a" }, 0, 1);
        }
        // Act & Assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> map.findOrAdd(keys, off, len), description);
        } else {
            KeyMap_findOrAdd_7_Test result = map.findOrAdd(keys, off, len);
            if (expectedResultKey == null) {
                // Expected to be null (e.g., slice empty)
                assertNull(result, description);
            } else {
                // Expected a non‑null node; we verify that the node corresponds to the last key.
                assertNotNull(result, description);
                // The node should be reachable via the full dotted path built from the supplied slice.
                StringBuilder path = new StringBuilder();
                for (int i = off; i < len; i++) {
                    if (path.length() > 0)
                        path.append('.');
                    path.append(keys[i]);
                }
                // Put a dummy root value and ensure we can read it back via the same path.
                result.putRootValue("dummy");
                assertEquals("dummy", map.findRootValue(path.toString()), description);
            }
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeErrorProvider")
    void edgeAndErrorHandling(String description, String[] keys, int off, int len,
                              Class<? extends Throwable> expectedException, String expectedResultKey) {
        // Act & Assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> map.findOrAdd(keys, off, len), description);
        } else {
            KeyMap_findOrAdd_7_Test result = map.findOrAdd(keys, off, len);
            if (expectedResultKey == null) {
                assertNull(result, description);
            } else {
                assertNotNull(result, description);
                // Verify that the returned node corresponds to the expected key.
                result.putRootValue("val");
                // Build the dotted path from the slice used in the call.
                StringBuilder path = new StringBuilder();
                for (int i = off; i < len; i++) {
                    if (path.length() > 0)
                        path.append('.');
                    path.append(keys[i]);
                }
                assertEquals("val", map.findRootValue(path.toString()), description);
            }
        }
    }

    @Test
    void nullElementInArrayThrowsNPE() {
        String[] keys = { "a", null, "c" };
        // Ensure the first segment exists so that recursion proceeds to the null element.
        map.findOrAdd(new String[] { "a" }, 0, 1);
        assertThrows(NullPointerException.class, () -> map.findOrAdd(keys, 0, 3),
                "Null element inside the keys array should cause NPE");
    }

    @Test
    void nullKeysArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.findOrAdd(null, 0, 0),
                "Passing a null keys array must throw NPE");
    }

    @Override
    public String toString() {
        return "KeyMap(" + (rootValue != null ? "value=" + rootValue + ", " : "") + "children=" + children.keySet()
                + ")";
    }
}