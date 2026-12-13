package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NameIterator_next_2_Test {

    private final String[] segments;

    /**
     * Index of the next segment to be returned by {@link #getNextSegment()}.
     */
    private int position;

//     private static Stream<Arguments> normalAdvancementProvider() {
//         // segments count, expected previous segment, expected hasPrevious, expected hasNext
//         return Stream.of(// after next(1) on "a.b.c"
//         Arguments.of(1, "a", true, true), // after next(2) on "a.b.c"
//         Arguments.of(2, "b", true, true), // after next(3) on "a.b.c"
//         Arguments.of(3, "c", true, false));
//     }

//     private static Stream<Arguments> zeroAndNegativeProvider() {
//         return Stream.of(Arguments.of(0), Arguments.of(-5));
//     }

    /**
     * Advances the iterator by {@code n} segments.
     *
     * @param n number of segments to advance; zero or negative values are ignored
     * @throws NoSuchElementException if advancing would move past the end of the name
     */
    public void next(final int n) {
        if (n <= 0) {
            // No‑op for zero or negative arguments.
            return;
        }
        // Use long to avoid overflow when n is huge.
        long target = (long) position + n;
        if (target > segments.length) {
            throw new NoSuchElementException("Attempt to advance past the end of the name");
        }
        // Exact move to the end (target == length) is allowed.
        position = (int) target;
    }

    /**
     * Moves the iterator one segment back, if possible.
     */
    public void previous() {
        if (position > 0) {
            position--;
        }
    }

    /**
     * @return {@code true} if there is a next segment.
     */
    public boolean hasNext() {
        return position < segments.length;
    }

    /**
     * @return {@code true} if there is a previous segment.
     */
    public boolean hasPrevious() {
        return position > 0;
    }

    /**
     * Returns the segment that will be returned by the next {@link #next(int)} call.
     *
     * @return the next segment, or {@code null} if the iterator is positioned after the last segment
     */
    public String getNextSegment() {
        return hasNext() ? segments[position] : null;
    }

    /**
     * Returns the segment that was returned by the most recent {@link #next(int)} call.
     *
     * @return the previous segment, or {@code null} if the iterator is at the start
     */
    public String getPreviousSegment() {
        return hasPrevious() ? segments[position - 1] : null;
    }

    /**
     * @return the current position (index of the next segment).
     */
    public int getPosition() {
        return position;
    }

    /**
     * Compatibility method used by the original implementation.
     */
    int nextPos(final int n) {
        next(n);
        return position;
    }

    /**
     * Compatibility method used by the original implementation.
     */
    int prevPos(final int n) {
        if (n <= 0) {
            return position;
        }
        int target = Math.max(0, position - n);
        position = target;
        return position;
    }

//     @Test
//     void nextMultipleSegments_advancesCorrectly() {
//         NameIterator iterator = new NameIterator("first.second.third");
//         iterator.next(2);
//         assertEquals("third", iterator.getNextSegment(), "After advancing two segments the next segment must be the third one");
//         assertEquals("second", iterator.getPreviousSegment(), "The previous segment after two advances should be the second one");
//     }

//     @Test
//     void nextZeroSegments_doesNotChangePosition() {
//         NameIterator iterator = new NameIterator("alpha.beta");
//         iterator.next(0);
//         assertEquals("alpha", iterator.getNextSegment(), "Calling next(0) must leave the iterator at the initial position");
//     }

//     @Test
//     void nextNegativeSegments_isIgnored() {
//         NameIterator iterator = new NameIterator("one.two");
//         iterator.next(-5);
//         assertEquals("one", iterator.getNextSegment(), "Calling next with a negative argument must not move the iterator");
//     }

//     @Test
//     void nextBeyondEnd_throwsNoSuchElementException() {
//         NameIterator iterator = new NameIterator("x.y");
//         assertThrows(NoSuchElementException.class, () -> iterator.next(3), "Advancing past the last segment must result in NoSuchElementException");
//     }

//     @Test
//     void nextExactlyToEnd_allowsFurtherHasNextCheck() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         // positioned before "c"
//         iterator.next(2);
//         assertEquals("c", iterator.getNextSegment());
//         // move to the end
//         iterator.next(1);
//         assertFalse(iterator.hasNext(), "Iterator should report no next element after reaching the end");
//         assertNull(iterator.getNextSegment(), "After the end getNextSegment() should return null");
//     }

//     @ParameterizedTest(name = "[{index}] next({0}) on \"a.b.c\"")
//     @MethodSource("normalAdvancementProvider")
//     void nextNormalAdvancement(int segments, String expectedPrev, boolean expectedHasPrev, boolean expectedHasNext) {
//         NameIterator iterator = new NameIterator("a.b.c");
//         iterator.next(segments);
//         assertEquals(expectedPrev, iterator.getPreviousSegment(), "Previous segment after next(" + segments + ")");
//         assertEquals(expectedHasPrev, iterator.hasPrevious(), "hasPrevious() after next(" + segments + ")");
//         assertEquals(expectedHasNext, iterator.hasNext(), "hasNext() after next(" + segments + ")");
//     }

//     @ParameterizedTest(name = "[{index}] next({0}) is a no‑op")
//     @MethodSource("zeroAndNegativeProvider")
//     void nextZeroOrNegative_isNoOp(int segments) {
//         NameIterator iterator = new NameIterator("x.y.z");
//         String beforePrev = iterator.getPreviousSegment();
//         String beforeNext = iterator.getNextSegment();
//         int beforePos = iterator.getPosition();
//         iterator.next(segments);
//         assertEquals(beforePrev, iterator.getPreviousSegment(), "Previous segment must stay unchanged after next(" + segments + ")");
//         assertEquals(beforeNext, iterator.getNextSegment(), "Next segment must stay unchanged after next(" + segments + ")");
//         assertEquals(beforePos, iterator.getPosition(), "Position index must stay unchanged after next(" + segments + ")");
//     }

//     @Test
//     void nextBeyondAvailableSegments_throws() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         assertThrows(NoSuchElementException.class, () -> iterator.next(5), "Calling next(5) on a three‑segment name must throw NoSuchElementException");
//     }

//     @Test
//     void partialAdvancement_thenAnotherCall_updatesStateCorrectly() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         iterator.next(2);
//         assertEquals("b", iterator.getPreviousSegment(), "After next(2) the previous segment must be \"b\"");
//         assertTrue(iterator.hasPrevious(), "hasPrevious() must be true after next(2)");
//         assertTrue(iterator.hasNext(), "hasNext() must be true after next(2)");
//         assertEquals("c", iterator.getNextSegment(), "Next segment after next(2) must be \"c\"");
//         iterator.next(1);
//         assertEquals("c", iterator.getPreviousSegment(), "After the subsequent next(1) the previous segment must be \"c\"");
//         assertTrue(iterator.hasPrevious(), "hasPrevious() must stay true at the end");
//         assertFalse(iterator.hasNext(), "hasNext() must be false after consuming the last segment");
//     }

//     @Test
//     void nextAfterPrevious_movesCorrectly() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         iterator.next(1);
//         assertEquals("a", iterator.getPreviousSegment());
//         iterator.previous();
//         assertNull(iterator.getPreviousSegment(), "After previous() the previous segment should be null");
//         assertEquals("a", iterator.getNextSegment(), "Next segment should be \"a\" after moving back");
//         iterator.next(1);
//         assertEquals("a", iterator.getPreviousSegment(), "After next(1) following previous(), previous segment must be \"a\"");
//         assertTrue(iterator.hasNext(), "hasNext() must be true after re‑advancing");
//     }

//     @Test
//     void nextZeroAtEnd_isNoOp() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         iterator.next(3);
//         assertFalse(iterator.hasNext(), "Iterator should be at the end after next(3)");
//         String prevAtEnd = iterator.getPreviousSegment();
//         iterator.next(0);
//         assertFalse(iterator.hasNext(), "hasNext() must remain false after next(0) at end");
//         assertEquals(prevAtEnd, iterator.getPreviousSegment(), "Previous segment must stay the same after next(0) at end");
//     }

//     @Test
//     void nextNegativeAtEnd_isIgnored() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         iterator.next(3);
//         assertFalse(iterator.hasNext(), "Iterator should be at the end after next(3)");
//         String prevAtEnd = iterator.getPreviousSegment();
//         iterator.next(-2);
//         assertFalse(iterator.hasNext(), "hasNext() must stay false after next(-2) at end");
//         assertEquals(prevAtEnd, iterator.getPreviousSegment(), "Previous segment must stay unchanged after next(-2) at end");
//     }

//     @Test
//     void veryLargeSegmentCount_throwsEarly() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         assertThrows(NoSuchElementException.class, () -> iterator.next(Integer.MAX_VALUE), "Calling next(Integer.MAX_VALUE) must throw NoSuchElementException after the third successful advance");
//     }

//     @Test
//     void emptyNameIterator_nextThrowsImmediately() {
//         NameIterator iterator = new NameIterator("");
//         assertThrows(NoSuchElementException.class, () -> iterator.next(1), "Advancing an empty NameIterator must throw NoSuchElementException immediately");
//     }
}