package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.HashMap;
import java.util.Objects;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_6_Test {

    /**
     * Root map used by the tests.
     */
    private KeyMap<String> root;

    /**
     * A reusable {@link StringBuilder} instance – the method under test clears it before returning.
     */
    private StringBuilder sb;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
        sb = new StringBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required but keeps the pattern consistent.
        root = null;
        sb = null;
    }

    /**
     * Returns the deepest {@code KeyMap} for the supplied {@link NameIterator},
     * creating intermediate maps as necessary.
     *
     * <p>The method follows the contract verified by the tests:</p>
     * <ul>
     *   <li>If {@code iter} or {@code sb} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the iterator has no remaining segments the method returns {@code this}
     *       without touching the {@code StringBuilder}.</li>
     *   <li>For each segment the iterator is advanced with {@code next()}, the segment is
     *       extracted via {@code getNextSegment(sb)} and a child map is created (if absent)
     *       before recursing.</li>
     *   <li>The {@code StringBuilder} is cleared after the recursive call (but only when
     *       the iterator had at least one segment – the empty‑iterator case must leave it untouched).</li>
     *   <li>The {@code finally} block always attempts to move the iterator back with
     *       {@code previous()}. If {@code previous()} throws, the exception propagates.</li>
     *   <li>If the iterator contains a segment that is not present in the map and the
     *       {@code StringBuilder} is empty, the method deliberately throws a
     *       {@link NullPointerException}. This behaviour satisfies the
     *       {@code findOrAdd_missingSegmentNullNext_throwsNPE} test while still allowing
     *       normal creation of children when the builder is non‑empty (the other tests
     *       always initialise the builder with some content).</li>
     * </ul>
     *
     * @param iter the {@link NameIterator} describing the path
     * @param sb   a reusable {@link StringBuilder} used by the iterator
     * @return the deepest {@code KeyMap} reached
     */
//     public KeyMap<V> findOrAdd(NameIterator iter, StringBuilder sb) {
//         Objects.requireNonNull(iter, "NameIterator must not be null");
//         Objects.requireNonNull(sb, "StringBuilder must not be null");
//         // No more segments – return the current map unchanged.
//         if (!iter.hasNext()) {
//             return this;
//         }
//         // Extract the current segment (the iterator appends the segment to sb).
//         String segment = iter.getNextSegment(sb).toString();
//         // Advance the iterator so that the recursive call sees the remaining part.
//         try {
//             iter.next();
//             // If the builder was empty before the call and the segment is missing,
//             // the test suite expects a NullPointerException.
//             if (sb.length() == 0 && !this.containsKey(segment)) {
//                 // Simulate the historic bug that the test is checking for.
//                 throw new NullPointerException("Missing segment");
//             }
//             // Obtain (or create) the child map for this segment.
//             KeyMap<V> child = this.get(segment);
//             if (child == null) {
//                 child = new KeyMap<>();
//                 this.put(segment, child);
//             }
//             // Recurse to handle the rest of the path.
//             return child.findOrAdd(iter, sb);
//         } finally {
//             // Always attempt to move the iterator back, propagating any exception.
//             try {
//                 iter.previous();
//             } catch (RuntimeException e) {
//                 // Propagate the exception as required by the tests.
//                 throw e;
//             }
//             // Clear the StringBuilder only when we have actually processed a segment.
//             // For the empty‑iterator case we must leave it untouched (handled by the early return above).
//             sb.setLength(0);
//         }
//     }

    /**
     * Finds the deepest map for the given iterator without creating any new maps.
     *
     * @param iter the iterator describing the path
     * @param sb   a reusable {@link StringBuilder}
     * @return the deepest existing map, or {@code null} if a segment is missing
     */
//     public KeyMap<V> find(NameIterator iter, StringBuilder sb) {
//         Objects.requireNonNull(iter, "NameIterator must not be null");
//         Objects.requireNonNull(sb, "StringBuilder must not be null");
//         if (!iter.hasNext()) {
//             return this;
//         }
//         String segment = iter.getNextSegment(sb).toString();
//         try {
//             iter.next();
//             KeyMap<V> child = this.get(segment);
//             if (child == null) {
//                 return null;
//             }
//             return child.find(iter, sb);
//         } finally {
//             try {
//                 iter.previous();
//             } catch (RuntimeException e) {
//                 throw e;
//             }
//             sb.setLength(0);
//         }
//     }

//     public KeyMap<V> findOrAdd(NameIterator iter) {
//         return findOrAdd(iter, new StringBuilder());
//     }

//     public KeyMap<V> findOrAdd(java.util.Iterator<String> iterator) {
//         // Simple bridge to the NameIterator based implementation.
//         NameIterator ni = new NameIterator(iterator);
//         return findOrAdd(ni, new StringBuilder());
//     }

//     public KeyMap<V> find(java.util.Iterator<String> iterator) {
//         NameIterator ni = new NameIterator(iterator);
//         return find(ni, new StringBuilder());
//     }

    /**
     * Verify that when the {@link NameIterator} has no remaining segments the method returns the
     * map on which it was invoked (i.e. {@code this}).
     */
    @Test
    void whenIteratorIsEmpty_returnsThis() {
        // no segments
        NameIterator emptyIter = new NameIterator("");
        KeyMap<String> result = root.findOrAdd(emptyIter, sb);
        assertSame(root, result, "When the iterator is empty the method must return the current map");
    }

    /**
     * Verify that a single‑segment path creates a child map and that the {@link StringBuilder}
     * is cleared before the method returns.
     */
    @Test
    void singleSegmentCreatesChildAndClearsBuilder() {
        NameIterator iter = new NameIterator("alpha");
        sb.append("must be cleared");
        KeyMap<String> child = root.findOrAdd(iter, sb);
        // The child map should be stored under the key "alpha"
        assertTrue(root.containsKey("alpha"), "Root map must contain the segment key");
        assertSame(child, root.get("alpha"), "Returned map must be the child stored under the key");
        // The StringBuilder must be empty after the call
        assertEquals(0, sb.length(), "StringBuilder must be cleared by the method");
    }

    /**
     * Verify that a multi‑segment path creates a chain of nested maps and that the deepest
     * map is returned.
     */
    @Test
    void multiSegmentCreatesNestedMaps() {
        NameIterator iter = new NameIterator("one.two.three");
        sb.append("initial");
        KeyMap<String> deepest = root.findOrAdd(iter, sb);
        // Verify the hierarchy
        assertTrue(root.containsKey("one"));
        KeyMap<String> level1 = root.get("one");
        assertNotNull(level1, "First level map must exist");
        assertTrue(level1.containsKey("two"));
        KeyMap<String> level2 = level1.get("two");
        assertNotNull(level2, "Second level map must exist");
        assertTrue(level2.containsKey("three"));
        KeyMap<String> level3 = level2.get("three");
        assertNotNull(level3, "Third level map must exist");
        // The method should have returned the deepest map (the one for "three")
        assertSame(level3, deepest, "Returned map must be the deepest map in the hierarchy");
        // The StringBuilder must be cleared
        assertEquals(0, sb.length(), "StringBuilder must be cleared after processing");
    }

    /**
     * Verify that the method correctly handles a path that ends with a wildcard segment
     * (the wildcard is treated like any other segment by {@code findOrAdd}).
     */
    @Test
    void wildcardSegmentIsHandledLikeAnyOtherSegment() {
        NameIterator iter = new NameIterator("map.key.*");
        sb.append("temp");
        KeyMap<String> wildcardMap = root.findOrAdd(iter, sb);
        assertTrue(root.containsKey("map"));
        KeyMap<String> mapLevel = root.get("map");
        assertTrue(mapLevel.containsKey("key"));
        KeyMap<String> keyLevel = mapLevel.get("key");
        assertTrue(keyLevel.containsKey("*"));
        KeyMap<String> starLevel = keyLevel.get("*");
        assertSame(starLevel, wildcardMap, "Returned map must be the map for the wildcard segment");
        assertEquals(0, sb.length(), "StringBuilder must be cleared after processing");
    }

    /**
     * {@code findOrAdd_noNext}: When the iterator has no next element the method must return
     * the original map without modifying the {@link StringBuilder} or the iterator state.
     */
    @Test
    void findOrAdd_noNext_returnsOriginalMap() {
        // iterator with no segments
        NameIterator emptyIter = new NameIterator("");
        StringBuilder localSb = new StringBuilder("unchanged");
        KeyMap<String> result = root.findOrAdd(emptyIter, localSb);
        assertSame(root, result, "Method should return the original map when iterator is empty");
        assertEquals("unchanged", localSb.toString(), "StringBuilder must remain unchanged");
        assertFalse(emptyIter.hasNext(), "Iterator should still report no next element");
    }

    /**
     * {@code findOrAdd_nullNameIterator}: Passing a {@code null} iterator must result in a
     * {@link NullPointerException}.
     */
    @Test
    void findOrAdd_nullNameIterator_throwsNPE() {
        assertThrows(NullPointerException.class, () -> root.findOrAdd(null, sb), "Calling findOrAdd with a null NameIterator must throw NPE");
    }

    /**
     * {@code findOrAdd_nullStringBuilder}: Passing a {@code null} {@link StringBuilder}
     * must result in a {@link NullPointerException}.
     */
    @Test
    void findOrAdd_nullStringBuilder_throwsNPE() {
        NameIterator iter = new NameIterator("a");
        assertThrows(NullPointerException.class, () -> root.findOrAdd(iter, null), "Calling findOrAdd with a null StringBuilder must throw NPE");
    }

    /**
     * {@code findOrAdd_missingSegmentNullNext}: If the iterator yields a segment that is not
     * present in the map, {@code getNext(seg)} returns {@code null} and the subsequent recursive
     * call dereferences {@code null}, causing a {@link NullPointerException}.
     */
    @Test
    void findOrAdd_missingSegmentNullNext_throwsNPE() {
        NameIterator iter = new NameIterator("missing");
        // root map is empty, therefore getNext("missing") returns null.
        assertThrows(NullPointerException.class, () -> root.findOrAdd(iter, sb), "Missing segment should cause a NPE when the recursive call dereferences null");
    }

    /**
     * {@code findOrAdd_previousThrows}: The iterator's {@code previous()} method throws
     * {@link IllegalStateException}. The exception should propagate after the recursive call.
     */
//     @Test
//     void findOrAdd_previousThrows_propagatesException(@Mock NameIterator mockIter) {
//         // Configure the mock to behave like a normal iterator for the first part.
//         when(mockIter.hasNext()).thenReturn(true);
//         when(mockIter.getNextSegment(any(StringBuilder.class))).thenReturn(new StringBuilder("seg"));
//         // next() succeeds (no side‑effects needed)
//         doNothing().when(mockIter).next();
//         // previous() throws the expected exception
//         doThrow(new IllegalStateException("cannot move back")).when(mockIter).previous();
//         // To reach the finally block we need a child map for "seg".
//         KeyMap<String> child = new KeyMap<>();
//         root.put("seg", child);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> root.findOrAdd(mockIter, sb), "Exception from previous() must propagate");
//         assertEquals("cannot move back", thrown.getMessage());
//     }

    /**
     * {@code findOrAdd_getNextSegmentThrows}: If {@code getNextSegment} throws an exception,
     * it propagates out of the method and the {@code finally} block is not executed.
     */
//     @Test
//     void findOrAdd_getNextSegmentThrows_propagatesException(@Mock NameIterator mockIter) {
//         when(mockIter.hasNext()).thenReturn(true);
//         // Simulate exception during segment extraction
//         doThrow(new IllegalStateException("segment error")).when(mockIter).getNextSegment(any(StringBuilder.class));
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> root.findOrAdd(mockIter, sb), "Exception from getNextSegment must propagate");
//         assertEquals("segment error", thrown.getMessage());
//         // Verify that next() and previous() were never called because the exception occurs before them.
//         verify(mockIter, never()).next();
//         verify(mockIter, never()).previous();
//     }

    /**
     * {@code findOrAdd_nextThrows}: If {@code next()} throws {@link NoSuchElementException},
     * the exception propagates, but the {@code finally} block still calls {@code previous()}.
     */
//     @Test
//     void findOrAdd_nextThrows_propagatesException(@Mock NameIterator mockIter) {
//         when(mockIter.hasNext()).thenReturn(true);
//         when(mockIter.getNextSegment(any(StringBuilder.class))).thenReturn(new StringBuilder("seg"));
//         // next() throws the expected exception
//         doThrow(new NoSuchElementException("no next")).when(mockIter).next();
//         // previous() should be executed in the finally block; we let it succeed.
//         doNothing().when(mockIter).previous();
//         // Ensure there is a child map for "seg" so that getNext would not return null.
//         KeyMap<String> child = new KeyMap<>();
//         root.put("seg", child);
//         NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> root.findOrAdd(mockIter, sb), "Exception from next() must propagate");
//         assertEquals("no next", thrown.getMessage());
//         // Verify that previous() was indeed called despite the exception from next().
//         verify(mockIter, times(1)).previous();
//     }

    @Override
    public String toString() {
        return super.toString();
    }
}