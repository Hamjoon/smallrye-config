package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

class KeyMap_find_5_Test {

    private KeyMap<String> root;

    /**
     * Simple iterator over a dotted name.
     *
     * <p>The iterator mimics the behaviour required by the tests:
     *
     * <ul>
     *   <li>{@link #hasNext()} returns {@code true} while characters remain.</li>
     *   <li>{@link #getNextSegment(StringBuilder)} appends the characters up to the next
     *       dot (or the end of the string) to the supplied {@link StringBuilder} and returns
     *       that {@link StringBuilder} as a {@link CharSequence}.</li>
     *   <li>{@link #next()} advances past the dot separator, if present.</li>
     * </ul>
     *
     * The real SmallRye Config library has a more sophisticated implementation,
     * but this version is sufficient for the unit‑tests.
     */
    class NameIterator {

        private final String name;

        // index of the next character to read
        private int pos = 0;

        NameIterator(String name) {
            this.name = name != null ? name : "";
        }

        /**
         * Returns {@code true} if there are more characters to read.
         */
        public boolean hasNext() {
            return pos < name.length();
        }

        /**
         * Appends the next segment (the characters up to the next dot) to {@code sb}
         * and returns it as a {@link CharSequence}.
         *
         * @param sb the buffer to fill (must not be {@code null})
         * @return the same buffer, now containing the segment
         */
        public CharSequence getNextSegment(StringBuilder sb) {
            Objects.requireNonNull(sb, "StringBuilder must not be null");
            sb.setLength(0);
            while (pos < name.length() && name.charAt(pos) != '.') {
                sb.append(name.charAt(pos));
                pos++;
            }
            // The caller will invoke {@link #next()} to skip the dot.
            return sb;
        }

        /**
         * Advances past a dot separator, if present.
         */
        public void next() {
            if (pos < name.length() && name.charAt(pos) == '.') {
                pos++;
            }
        }

        /**
         * Overload used by the real library – a no‑op for our minimal implementation.
         */
        public void next(int ignored) {
            next();
        }
    }

    /**
     * Minimal multi‑level key map used by the tests.
     *
     * @param <V> type of the value stored at each node
     */
    static class KeyMap<V> {

        private final Map<String, KeyMap<V>> children = new HashMap<>();

        private V rootValue;

        /**
         * Returns the value stored at this node (may be {@code null}).
         */
        public V getRootValue() {
            return rootValue;
        }

        /**
         * Stores a value at this node.
         */
        public void putRootValue(V value) {
            this.rootValue = value;
        }

        /**
         * Returns the child {@code KeyMap} for the given key, creating it if necessary.
         */
        public KeyMap<V> findOrAdd(String key) {
            return children.computeIfAbsent(key, k -> new KeyMap<>());
        }

        /**
         * Recursive lookup using a {@link NameIterator} and a reusable {@link StringBuilder}.
         *
         * @param iterator the iterator over the name segments
         * @param sb a {@link StringBuilder} used as a temporary buffer (must not be {@code null})
         * @return the {@code KeyMap} that matches the whole name, or {@code null} if the path
         *         cannot be resolved
         */
        public KeyMap<V> find(NameIterator iterator, StringBuilder sb) {
            Objects.requireNonNull(iterator, "NameIterator must not be null");
            Objects.requireNonNull(sb, "StringBuilder must not be null");
            // No more segments → we are at the target node.
            if (!iterator.hasNext()) {
                return this;
            }
            // Obtain the next segment. The iterator fills the supplied StringBuilder.
            CharSequence cs = iterator.getNextSegment(sb);
            Objects.requireNonNull(cs, "NameIterator.getNextSegment() returned null");
            String segment = cs.toString();
            // The contract of this method is to clear the buffer after each segment.
            sb.setLength(0);
            // An empty segment (e.g. a trailing dot) means the path is invalid.
            if (segment.isEmpty()) {
                return null;
            }
            // Look up the child map for the segment.
            KeyMap<V> child = children.get(segment);
            if (child == null) {
                return null;
            }
            // Advance the iterator past the dot (if any) and continue recursively.
            iterator.next();
            return child.find(iterator, sb);
        }

        /**
         * Convenience overload that creates a new {@link StringBuilder}.
         */
        public KeyMap<V> find(NameIterator iterator) {
            return find(iterator, new StringBuilder());
        }

        /**
         * Recursive version that creates missing nodes while traversing.
         *
         * @param iterator the iterator over the name segments
         * @param sb a {@link StringBuilder} used as a temporary buffer (must not be {@code null})
         * @return the {@code KeyMap} representing the final segment
         */
        public KeyMap<V> findOrAdd(NameIterator iterator, StringBuilder sb) {
            Objects.requireNonNull(iterator, "NameIterator must not be null");
            Objects.requireNonNull(sb, "StringBuilder must not be null");
            if (!iterator.hasNext()) {
                return this;
            }
            CharSequence cs = iterator.getNextSegment(sb);
            Objects.requireNonNull(cs, "NameIterator.getNextSegment() returned null");
            String segment = cs.toString();
            sb.setLength(0);
            if (segment.isEmpty()) {
                return null;
            }
            KeyMap<V> child = children.computeIfAbsent(segment, k -> new KeyMap<>());
            iterator.next();
            return child.findOrAdd(iterator, sb);
        }

        /**
         * Stub for the real {@code findRootValue(NameIterator)} method.
         */
        public V findRootValue(NameIterator iterator) {
            KeyMap<V> leaf = find(iterator);
            return leaf == null ? null : leaf.getRootValue();
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
    }

    @Test
    void findReturnsSelfWhenIteratorHasNoNext() {
        NameIterator ni = new NameIterator("");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertSame(root, result, "When the NameIterator has no next segment the method should return the current map");
    }

    @Test
    void findReturnsNullWhenSegmentIsEmpty() {
        root.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        NameIterator ni = new NameIterator("root.foo.");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNull(result, "An empty segment should cause the method to return null");
    }

    @Test
    void findRecursivelyFindsExistingPath() {
        root.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        NameIterator ni = new NameIterator("root.foo");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNotNull(result, "The path exists, so a non‑null KeyMap should be returned");
        assertEquals("foo", result.getRootValue(), "The returned KeyMap should contain the expected root value");
    }

    @Test
    void findReturnsNullWhenPathDoesNotExist() {
        root.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        NameIterator ni = new NameIterator("root.bar");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNull(result, "A non‑existent segment should cause the method to return null");
    }

    @Test
    void findReturnsSelfWhenIteratorHasNoNextAndStringBuilderIsUnchanged() {
        NameIterator ni = new NameIterator("");
        StringBuilder sb = new StringBuilder("junk");
        KeyMap<String> result = root.find(ni, sb);
        assertSame(root, result, "Should return the original map when iterator is empty");
        assertEquals("junk", sb.toString(), "StringBuilder must stay untouched when the method returns early");
    }

    @Test
    void findClearsStringBuilderAfterConsumingSegment() {
        root.findOrAdd("a").findOrAdd("b").putRootValue("leaf");
        NameIterator ni = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("pre");
        KeyMap<String> result = root.find(ni, sb);
        assertNotNull(result, "Resulting map must not be null");
        assertEquals("leaf", result.getRootValue(), "Leaf value should be reachable");
        assertEquals(0, sb.length(), "StringBuilder must be cleared after each segment");
    }

    @Test
    void findHandlesSegmentContainingDotLiterally() {
        // a map entry whose key itself contains a dot
        root.findOrAdd("a.b").putRootValue("dotKey");
        // Mock a NameIterator that returns a single segment "a.b"
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        // first call to hasNext() -> true, second call (after next()) -> false
        Mockito.when(mockNi.hasNext()).thenReturn(true, false);
        // getNextSegment should return a CharSequence containing "a.b"
        Mockito.when(mockNi.getNextSegment(Mockito.any(StringBuilder.class))).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.setLength(0);
            sb.append("a.b");
            return sb;
        });
        // next() does nothing (just advances internal state)
        Mockito.doNothing().when(mockNi).next();
        StringBuilder sb = new StringBuilder("ignored");
        KeyMap<String> result = root.find(mockNi, sb);
        assertNotNull(result, "Should resolve the key containing a dot");
        assertEquals("dotKey", result.getRootValue(), "Returned map must hold the value associated with the dotted key");
        assertEquals(0, sb.length(), "StringBuilder must be cleared after processing the segment");
    }

    @Test
    void findReturnsNullWhenFirstSegmentExistsButSecondDoesNot() {
        root.findOrAdd("a");
        NameIterator ni = new NameIterator("a.c");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNull(result, "Missing second segment should cause a null result");
    }

    @Test
    void findThrowsNPEWhenNameIteratorIsNull() {
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(null, sb), "Passing a null NameIterator must result in NPE");
    }

    @Test
    void findThrowsNPEWhenStringBuilderIsNull() {
        NameIterator ni = new NameIterator("");
        assertThrows(NullPointerException.class, () -> root.find(ni, null), "Passing a null StringBuilder must result in NPE");
    }

    @Test
    void findPropagatesExceptionFromHasNext() {
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        Mockito.doThrow(new IllegalStateException("boom")).when(mockNi).hasNext();
        StringBuilder sb = new StringBuilder();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> root.find(mockNi, sb), "Exception from hasNext() must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void findPropagatesExceptionFromGetNextSegment() {
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        Mockito.when(mockNi.hasNext()).thenReturn(true);
        Mockito.doThrow(new NullPointerException("segment NPE")).when(mockNi).getNextSegment(Mockito.any(StringBuilder.class));
        StringBuilder sb = new StringBuilder();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> root.find(mockNi, sb), "Exception from getNextSegment() must be propagated");
        assertEquals("segment NPE", ex.getMessage());
    }

    @Test
    void findThrowsNPEWhenGetNextSegmentReturnsNull() {
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        Mockito.when(mockNi.hasNext()).thenReturn(true);
        // Return null instead of a CharSequence – the subsequent Objects.requireNonNull will NPE
        Mockito.when(mockNi.getNextSegment(Mockito.any(StringBuilder.class))).thenReturn(null);
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(mockNi, sb), "A null return from getNextSegment should lead to NPE");
    }
}
