package io.smallrye.config;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_6_Test {

    /**
     * Iterator over dot‑separated name segments.
     * <p>
     * The iterator works on a simple {@code String} path such as {@code "a.b.c"}.
     * It provides {@code hasNext()}, {@code getNextSegment(StringBuilder)},
     * {@code next()} and {@code previous()} methods required by {@link KeyMap}.
     */
    class NameIterator {

        private final String[] segments;

        private int index = 0;

        /**
         * Creates a new iterator for the supplied path.
         *
         * @param path a dot‑separated path; an empty or {@code null} path results in no segments
         */
        NameIterator(String path) {
            if (path == null || path.isEmpty()) {
                this.segments = new String[0];
            } else {
                // split on '.' but keep empty tokens out (e.g. "a..b" → ["a","", "b"])
                this.segments = path.split("\\.", -1);
            }
        }

        /**
         * Returns {@code true} if there is another segment to process.
         */
        public boolean hasNext() {
            return index < segments.length;
        }

        /**
         * Appends the current segment to the supplied {@link StringBuilder} and returns it.
         *
         * @param sb the {@link StringBuilder} to receive the segment
         * @return the same {@link StringBuilder} instance
         */
        public StringBuilder getNextSegment(StringBuilder sb) {
            sb.append(segments[index]);
            return sb;
        }

        /**
         * Advances the iterator to the next segment.
         */
        public void next() {
            if (hasNext()) {
                index++;
            }
        }

        /**
         * Moves the iterator back to the previous segment.
         */
        public void previous() {
            if (index > 0) {
                index--;
            }
        }
    }

    /**
     * --------------  Helper to create a real NameIterator -------------- **
     */
    private NameIterator nameIterator(String path) {
        return new NameIterator(path);
    }

    /**
     * --------------  Helper to create a mock NameIterator -------------- **
     */
    private NameIterator mockNameIterator(String... segments) {
        NameIterator mock = mock(NameIterator.class);
        AtomicInteger idx = new AtomicInteger(0);
        int len = segments.length;
        // hasNext() – true while there are remaining segments
        when(mock.hasNext()).thenAnswer(inv -> idx.get() < len);
        // getNextSegment – appends the current segment to the supplied StringBuilder
        when(mock.getNextSegment(any(StringBuilder.class))).thenAnswer(inv -> {
            StringBuilder sb = inv.getArgument(0);
            sb.append(segments[idx.get()]);
            return sb;
        });
        // next() – move forward
        doAnswer(inv -> {
            idx.incrementAndGet();
            return null;
        }).when(mock).next();
        // previous() – move backward
        doAnswer(inv -> {
            idx.decrementAndGet();
            return null;
        }).when(mock).previous();
        return mock;
    }

    /**
     * Finds the deepest {@link KeyMap} for the given {@link NameIterator} or creates the
     * missing levels on the way.
     *
     * @param iterator the iterator over the name segments; must not be {@code null}
     * @param sb       a reusable {@link StringBuilder} used to build each segment
     * @return the {@link KeyMap} that corresponds to the last segment
     * @throws NullPointerException if {@code iterator} is {@code null}
     */
//     public KeyMap<V> findOrAdd(NameIterator iterator, StringBuilder sb) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         // No more segments → this map is the leaf
//         if (!iterator.hasNext()) {
//             return this;
//         }
//         // Ensure the StringBuilder is empty before we start building the next segment
//         sb.setLength(0);
//         iterator.getNextSegment(sb);
//         String segment = sb.toString();
//         // Move the iterator forward so that recursive calls work on the next segment
//         iterator.next();
//         // Retrieve an existing child or create a new one
//         KeyMap<V> child = this.get(segment);
//         if (child == null) {
//             child = new KeyMap<>();
//             this.put(segment, child);
//         }
//         // Recurse to handle the remaining segments
//         KeyMap<V> result = child.findOrAdd(iterator, sb);
//         // After the recursion the StringBuilder must be cleared and the iterator restored
//         sb.setLength(0);
//         iterator.previous();
//         return result;
//     }

    /**
     * Overload that creates a fresh {@link StringBuilder} for the caller.
     *
     * @param iterator the iterator over the name segments
     * @return the deepest {@link KeyMap}
     */
//     public KeyMap<V> findOrAdd(NameIterator iterator) {
//         return findOrAdd(iterator, new StringBuilder());
//     }

    /**
     * Simple {@code find} implementation that does not create missing nodes.
     * It is not used by the current test suite but is provided for API completeness.
     *
     * @param iterator the iterator over the name segments
     * @param sb       a reusable {@link StringBuilder}
     * @return the deepest existing {@link KeyMap} or {@code null} if a segment is missing
     */
//     public KeyMap<V> find(NameIterator iterator, StringBuilder sb) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         if (!iterator.hasNext()) {
//             return this;
//         }
//         sb.setLength(0);
//         iterator.getNextSegment(sb);
//         String segment = sb.toString();
//         iterator.next();
//         KeyMap<V> child = this.get(segment);
//         if (child == null) {
//             // restore state before returning
//             sb.setLength(0);
//             iterator.previous();
//             return null;
//         }
//         KeyMap<V> result = child.find(iterator, sb);
//         sb.setLength(0);
//         iterator.previous();
//         return result;
//     }

    /**
     * Creates a real {@link NameIterator} for the supplied dot‑separated path.
     */
    private NameIterator realNameIterator(String path) {
        return new NameIterator(path);
    }

    @Test
    void shouldReturnSelfWhenIteratorHasNoNext() {
        // Given – an empty iterator (no segments)
        NameIterator emptyIter = realNameIterator("");
        KeyMap<String> root = new KeyMap<>();
        // When – invoking the method directly
        KeyMap<String> result = root.findOrAdd(emptyIter, new StringBuilder());
        // Then – the same instance is returned and no map entries are created
        assertSame(root, result, "When there is nothing to iterate the method must return 'this'");
        assertTrue(root.isEmpty(), "No entries should have been added");
    }

    @Test
    void shouldCreateNestedMapsForTwoSegments() {
        // Given – a path with two segments "a.b"
        NameIterator iter = realNameIterator("a.b");
        KeyMap<String> root = new KeyMap<>();
        // When – calling the focal method
        KeyMap<String> leaf = root.findOrAdd(iter, new StringBuilder());
        // Then – a nested structure a → b must exist
        assertNotNull(root.get("a"), "First segment 'a' must be present");
        KeyMap<String> second = root.get("a");
        assertNotNull(second.get("b"), "Second segment 'b' must be present");
        // The leaf returned is the map that corresponds to the last segment
        assertSame(second.get("b"), leaf, "Returned map must be the leaf for the last segment");
    }

    @Test
    void shouldResetStringBuilderAndCallPreviousOnIterator() {
        // Given – a mocked NameIterator that pretends to have a single segment "seg"
        NameIterator mockIter = mock(NameIterator.class);
        when(mockIter.hasNext()).thenReturn(true).thenReturn(false);
        when(mockIter.getNextSegment(any(StringBuilder.class))).thenAnswer(inv -> {
            StringBuilder sb = inv.getArgument(0);
            sb.append("seg");
            return sb;
        });
        doNothing().when(mockIter).next();
        doNothing().when(mockIter).previous();
        KeyMap<String> root = new KeyMap<>();
        StringBuilder sb = new StringBuilder("initial");
        // When – invoking the focal method
        KeyMap<String> result = root.findOrAdd(mockIter, sb);
        // Then – a child map for "seg" must have been created
        assertNotNull(root.get("seg"), "Child map for the segment must exist");
        // The StringBuilder must be cleared after the recursion finishes
        assertEquals(0, sb.length(), "StringBuilder must be reset to length 0");
        // The iterator's previous() method must have been called exactly once
        verify(mockIter, times(1)).previous();
        // The result should be the newly created child map
        assertSame(root.get("seg"), result, "Returned map must be the child created for the segment");
    }

    @Test
    @DisplayName("Adds a new child when the segment is not present")
    void shouldAddNewChildWhenSegmentNotPresent() {
        // Given – iterator over a single segment "alpha"
        NameIterator iter = mockNameIterator("alpha");
        KeyMap<String> root = new KeyMap<>();
        StringBuilder sb = new StringBuilder();
        // When
        KeyMap<String> result = root.findOrAdd(iter, sb);
        // Then
        assertNotNull(root.get("alpha"), "Child map for 'alpha' must have been created");
        assertSame(root.get("alpha"), result, "Returned map must be the newly created child");
        assertEquals(1, root.size(), "Root map should contain exactly one entry");
        assertEquals(0, sb.length(), "StringBuilder must be empty after the call");
    }

    @Test
    @DisplayName("Finds an existing child when the segment already exists")
    void shouldReuseExistingChildWhenSegmentPresent() {
        // Given – a pre‑populated child under key "beta"
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> existing = new KeyMap<>();
        root.put("beta", existing);
        NameIterator iter = mockNameIterator("beta");
        StringBuilder sb = new StringBuilder();
        // When
        KeyMap<String> result = root.findOrAdd(iter, sb);
        // Then
        assertSame(existing, result, "Method must return the already stored child");
        assertEquals(1, root.size(), "No new entry should have been added");
        assertEquals(0, sb.length(), "StringBuilder must be cleared");
    }

    @Test
    @DisplayName("Recurses through multiple segments and returns the deepest child")
    void shouldRecurseThroughMultipleSegments() {
        // Given – iterator over three segments "x", "y", "z"
        NameIterator iter = mockNameIterator("x", "y", "z");
        KeyMap<String> root = new KeyMap<>();
        StringBuilder sb = new StringBuilder();
        // When
        KeyMap<String> leaf = root.findOrAdd(iter, sb);
        // Then – hierarchy exists
        assertNotNull(root.get("x"));
        assertNotNull(root.get("x").get("y"));
        assertNotNull(root.get("x").get("y").get("z"));
        assertSame(root.get("x").get("y").get("z"), leaf, "Returned map must be the deepest child");
        assertEquals(0, sb.length(), "StringBuilder must be empty after recursion");
        // Verify that previous() was called three times (once per recursion level)
        verify(iter, times(3)).previous();
    }

    @Test
    @DisplayName("Iterator state is restored after recursion")
    void shouldRestoreIteratorStateAfterRecursion() {
        // Given – mock iterator over two segments "p", "q"
        NameIterator iter = mockNameIterator("p", "q");
        KeyMap<String> root = new KeyMap<>();
        StringBuilder sb = new StringBuilder();
        // When
        root.findOrAdd(iter, sb);
        // Then – previous() must have been called twice, restoring the cursor
        verify(iter, times(2)).previous();
        // The StringBuilder must be cleared
        assertEquals(0, sb.length(), "StringBuilder must be empty after the call");
    }

    @Test
    @DisplayName("StringBuilder is cleared before each recursive call")
    void shouldClearStringBuilderBeforeEachRecursiveCall() {
        // Given – mock iterator with two segments; we check the SB length on the second call
        NameIterator iter = mock(NameIterator.class);
        AtomicInteger callIdx = new AtomicInteger(0);
        when(iter.hasNext()).thenAnswer(inv -> callIdx.get() < 2);
        when(iter.getNextSegment(any(StringBuilder.class))).thenAnswer(inv -> {
            StringBuilder sb = inv.getArgument(0);
            // 1 for first, 2 for second
            int current = callIdx.incrementAndGet();
            if (current == 2) {
                // At the moment the second segment is about to be processed,
                // the StringBuilder must already have been cleared by the previous recursion level.
                assertEquals(0, sb.length(), "StringBuilder must be cleared before processing the second segment");
            }
            sb.append(current == 1 ? "first" : "second");
            return sb;
        });
        // Simulate next() and previous()
        doAnswer(inv -> {
            callIdx.incrementAndGet();
            return null;
        }).when(iter).next();
        doAnswer(inv -> {
            callIdx.decrementAndGet();
            return null;
        }).when(iter).previous();
        KeyMap<String> root = new KeyMap<>();
        StringBuilder sb = new StringBuilder("pre-filled");
        // When
        root.findOrAdd(iter, sb);
        // Then – after the whole operation the SB must be empty
        assertEquals(0, sb.length(), "StringBuilder must be empty after the whole method finishes");
    }

    @Test
    @DisplayName("Passing a null NameIterator results in NPE")
    void shouldThrowNPEWhenNameIteratorIsNull() {
        KeyMap<String> root = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> root.findOrAdd(null, new StringBuilder()), "Calling findOrAdd with a null NameIterator must throw NullPointerException");
    }

    @Override
    public String toString() {
        return super.toString();
    }
}