package io.smallrye.config;

import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_5_Test {

    private KeyMap<String> root;

    /**
     * Child maps, keyed by a segment name.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value stored directly on this map (the “root” value).
     */
//     private V rootValue;

    /**
     * Simple iterator over a dot‑separated path.  It preserves empty tokens
     * (important for tests that check behaviour with empty segments).
     */
    public static class NameIterator {

        private final String[] parts;

        private int index = 0;

        public NameIterator(String path) {
            // An empty string represents “no segments”.
            if (path == null) {
                throw new NullPointerException("path");
            }
            this.parts = path.isEmpty() ? new String[0] : path.split("\\.", -1);
        }

        /**
         * Returns {@code true} if there are more segments to read.
         */
        public boolean hasNext() {
            return index < parts.length;
        }

        /**
         * Returns the next segment and advances the iterator.
         * The supplied {@link StringBuilder} is not used by this minimal implementation,
         * but it matches the signature of the real library.
         *
         * @param sb a {@link StringBuilder} (ignored)
         * @return the next segment – may be an empty string; may be {@code null}
         */
        public String getNextSegment(StringBuilder sb) {
            if (!hasNext()) {
                return null;
            }
            // The real implementation would probably use the StringBuilder,
            // but for the tests a plain string is sufficient.
            return parts[index++];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test.
        root = new KeyMap<>();
        // Build a small hierarchy:
        // root -> foo -> bar (leaf)
        root.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("leaf");
        // Also add a sibling under root for negative tests.
        root.findOrAdd("root").findOrAdd("baz").putRootValue("sibling");
    }

    /**
     * Returns the value stored on this map, may be {@code null}.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Stores a value on this map.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Returns (or creates) a child map for the given {@code segment}.
     */
//     public KeyMap<V> findOrAdd(String segment) {
//         Objects.requireNonNull(segment, "segment");
//         return children.computeIfAbsent(segment, k -> new KeyMap<>());
//     }

    /**
     * Finds the {@link KeyMap} that corresponds to the path described by {@code iter}.
     * <p>
     * The algorithm follows the specification required by the tests:
     * <ul>
     *   <li>If {@code iter} has no remaining segments, {@code this} is returned.</li>
     *   <li>If a segment is empty (e.g. two consecutive dots or a trailing dot) the method returns {@code null}.</li>
     *   <li>If a segment cannot be resolved, {@code null} is returned.</li>
     *   <li>After a successful recursive call the supplied {@link StringBuilder} is cleared.</li>
     *   <li>If {@code iter} or {@code sb} are {@code null}, a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code NameIterator#getNextSegment(StringBuilder)} returns {@code null},
     *       the method will naturally throw a {@link NullPointerException} when the
     *       segment is used – exactly what the tests expect.</li>
     * </ul>
     *
     * @param iter the iterator over the path segments
     * @param sb   a reusable {@link StringBuilder} used by {@link NameIterator}
     * @return the leaf {@code KeyMap} or {@code null}
     */
//     public KeyMap<V> find(NameIterator iter, StringBuilder sb) {
//         Objects.requireNonNull(iter, "NameIterator must not be null");
//         Objects.requireNonNull(sb, "StringBuilder must not be null");
//         // No more segments – we have arrived at the map that should be returned.
//         if (!iter.hasNext()) {
//             return this;
//         }
//         // Obtain the next segment.  If the iterator returns {@code null} we let the
//         // NPE propagate (the test expects this behaviour).
//         String segment = iter.getNextSegment(sb);
//         // An empty segment ("") signals an invalid path – return {@code null}.
//         if (segment.isEmpty()) {
//             return null;
//         }
//         // Resolve the child map for the current segment.
//         KeyMap<String> child = children.get(segment);
//         if (child == null) {
//             // missing intermediate segment
//             return null;
//         }
//         // Recurse to resolve the rest of the path.
//         KeyMap<String> result = child.find(iter, sb);
//         // After returning from recursion the StringBuilder must be cleared.
//         sb.setLength(0);
//         return result;
//     }

    /**
     * When the {@link NameIterator} has no remaining segments, the method should
     * return the map it was invoked on (i.e. {@code this}).
     */
    @Test
    void findReturnsSelfWhenNoNext() {
        NameIterator emptyIter = new NameIterator("");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(emptyIter, sb);
        assertSame(root, result, "Expected the same map instance when iterator is empty");
    }

    /**
     * A trailing dot creates an empty segment; the method must return {@code null}
     * for such a path.
     */
    @Test
    void findReturnsNullOnEmptySegment() {
        NameIterator iter = new NameIterator("root.");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Expected null when an empty segment is encountered");
    }

    /**
     * If a segment cannot be resolved in the map hierarchy the method should
     * return {@code null}.
     */
    @Test
    void findReturnsNullWhenSegmentMissing() {
        NameIterator iter = new NameIterator("root.missing");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Expected null when a segment does not exist");
    }

    /**
     * When all segments are present the method should recursively navigate
     * and return the leaf {@code KeyMap} that corresponds to the last segment.
     */
    @Test
    void findRecursesAndReturnsLeaf() {
        // Path exists: root -> foo -> bar
        NameIterator iter = new NameIterator("root.foo.bar");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> leaf = root.findOrAdd("root").findOrAdd("foo").findOrAdd("bar");
        KeyMap<String> result = root.find(iter, sb);
        assertSame(leaf, result, "Expected the leaf map for a fully resolved path");
        // Verify that the leaf indeed holds the value we set up.
        assertEquals("leaf", result.getRootValue(), "Leaf map should contain the expected root value");
    }

    /**
     * A single segment that exists should be resolved to its child map.
     */
    @Test
    void find_whenSingleSegmentExists() {
        // arrange – add a child "a" under the root map
        KeyMap<String> child = root.findOrAdd("a");
        child.putRootValue("valueA");
        NameIterator iter = new NameIterator("a");
        StringBuilder sb = new StringBuilder();
        // act
        KeyMap<String> result = root.find(iter, sb);
        // assert
        assertSame(child, result, "The method should return the child map for key \"a\"");
        assertEquals("valueA", result.getRootValue(), "Child map should contain the expected value");
    }

    /**
     * A single segment that does not exist must result in {@code null}.
     */
    @Test
    void find_whenSingleSegmentDoesNotExist() {
        NameIterator iter = new NameIterator("x");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "When the segment is missing the method should return null");
    }

    /**
     * All segments exist – the deepest child should be returned.
     */
    @Test
    void find_whenMultipleSegmentsAllExist() {
        // build a → b → c hierarchy under root
        KeyMap<String> c = root.findOrAdd("a").findOrAdd("b").findOrAdd("c");
        c.putRootValue("cVal");
        NameIterator iter = new NameIterator("a.b.c");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertSame(c, result, "Should return the deepest child (key \"c\")");
        assertEquals("cVal", result.getRootValue());
    }

    /**
     * The second segment does not exist – the method should stop and return {@code null}.
     */
    @Test
    void find_whenIntermediateSegmentMissing() {
        // a exists, but a.x does not
        root.findOrAdd("a").putRootValue("aVal");
        NameIterator iter = new NameIterator("a.x.c");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Missing intermediate segment should cause a null result");
    }

    /**
     * Path containing an empty segment (two consecutive dots) must yield {@code null}.
     */
    @Test
    void find_whenSegmentIsEmpty() {
        NameIterator iter = new NameIterator("a..b");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Empty segment in the middle of the path should cause null");
    }

    /**
     * Leading empty segment (path starts with a dot) must yield {@code null}.
     */
    @Test
    void find_whenLeadingEmptySegment() {
        NameIterator iter = new NameIterator(".a");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Leading empty segment should cause null");
    }

    /**
     * Trailing empty segment (path ends with a dot) must yield {@code null}.
     */
    @Test
    void find_whenTrailingEmptySegment() {
        NameIterator iter = new NameIterator("a.");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Trailing empty segment should cause null");
    }

    /**
     * After a successful recursive lookup the {@link StringBuilder} must be cleared.
     */
    @Test
    void find_stringBuilderIsClearedAfterRecursiveCall() {
        // arrange – create a → b hierarchy
        root.findOrAdd("a").findOrAdd("b").putRootValue("bVal");
        NameIterator iter = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("initial-content");
        // act
        KeyMap<String> result = root.find(iter, sb);
        // assert
        assertNotNull(result, "Result should not be null for a valid path");
        assertEquals(0, sb.length(), "StringBuilder must be cleared (length == 0) after recursion");
    }

    /**
     * Passing a {@code null} {@link NameIterator} must throw {@link NullPointerException}.
     */
    @Test
    void find_whenNameIteratorIsNull() {
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(null, sb), "Calling find with a null NameIterator should throw NPE");
    }

    /**
     * Passing a {@code null} {@link StringBuilder} must throw {@link NullPointerException}.
     */
    @Test
    void find_whenStringBuilderIsNull() {
        NameIterator iter = new NameIterator("a.b");
        assertThrows(NullPointerException.class, () -> root.find(iter, null), "Calling find with a null StringBuilder should throw NPE");
    }

    /**
     * If {@link NameIterator#getNextSegment(StringBuilder)} returns {@code null},
     * the method will attempt to call {@code toString()} on it and therefore throw
     * a {@link NullPointerException}.
     */
    @Test
    void find_whenNameIteratorReturnsNullSegment(@Mock NameIterator mockIter) {
        // stub the iterator to behave as if it has a next segment but returns null for it
        when(mockIter.hasNext()).thenReturn(true);
        when(mockIter.getNextSegment(any())).thenReturn(null);
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(mockIter, sb), "A null segment from NameIterator should cause NPE");
    }

    @Override
    public String toString() {
        return "KeyMap(" + (rootValue == null ? "no value" : "value=" + rootValue) + ") " + children;
    }
}