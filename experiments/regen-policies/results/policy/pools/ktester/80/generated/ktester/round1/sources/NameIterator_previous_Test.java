package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class NameIterator_previous_Test {

    @Test
    void previousAfterSingleNext() {
        NameIterator it = new NameIterator("foo.bar");
        // initially positioned before the first segment
        assertEquals("foo", it.getNextSegment(), "First segment should be 'foo'");
        // move to after the first delimiter
        it.next();
        assertEquals("bar", it.getNextSegment(), "Second segment should be 'bar' after next()");
        // move back to the start of the first segment
        it.previous();
        assertEquals("foo", it.getNextSegment(), "After previous() we should be back at 'foo'");
    }

    @Test
    void previousWithoutHavingMoved() {
        NameIterator it = new NameIterator("alpha.beta");
        // Call previous() directly – should not throw and iterator stays at start
        it.previous();
        assertEquals("alpha", it.getNextSegment(), "Calling previous() before any next() must leave iterator at the first segment");
    }

    @Test
    void previousAfterGoingToEnd() {
        NameIterator it = new NameIterator("one.two.three");
        // position after the last character
        it.goToEnd();
        // At this point hasNext() is false; previous() should step back to the last segment
        it.previous();
        assertEquals("three", it.getNextSegment(), "After goToEnd() and previous(), iterator should point to the last segment");
    }

    @Test
    void multiplePreviousCallsAreIdempotent() {
        NameIterator it = new NameIterator("a.b.c");
        // now at 'b.c'
        it.next();
        // now at 'c'
        it.next();
        assertEquals("c", it.getNextSegment(), "Should be at last segment 'c'");
        // back to start of 'b'
        it.previous();
        assertEquals("b", it.getNextSegment(), "After first previous() we should see 'b'");
        // Calling previous() again should keep us at the start of the first segment
        it.previous();
        assertEquals("a", it.getNextSegment(), "After second previous() we should be back at 'a'");
        // Further previous() calls should not move before the beginning
        it.previous();
        assertEquals("a", it.getNextSegment(), "Further previous() calls must stay at the first segment");
    }

    @Test
    void previousWorksWithQuotedSegments() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // Walk to the quoted segment
        // now at "\"two.three\".four"
        it.next();
        assertEquals("two.three", it.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
        // Move to the final segment
        it.next();
        assertEquals("four", it.getNextSegment(), "Should now be at the final segment 'four'");
        // Step back twice
        // back to quoted segment
        it.previous();
        assertEquals("two.three", it.getNextSegment(), "After previous() we should be back at the quoted segment");
        // back to first segment
        it.previous();
        assertEquals("one", it.getNextSegment(), "After another previous() we should be back at the first segment");
    }

    /**
     * Verify that invoking {@code previous()} when the iterator is already
     * at the start moves the internal position to {@code -1} (a virtual
     * position before any character) and that {@code hasPrevious()} is false.
     */
    @Test
    void previousAtBeginningMovesToVirtualMinusOne() {
        NameIterator it = new NameIterator("alpha.beta");
        // explicit start – position should be 0
        it.goToStart();
        // step back once
        it.previous();
        assertEquals(-1, it.getPosition(), "After goToStart() and previous() the position must be -1");
        assertFalse(it.hasPrevious(), "hasPrevious() must be false when position is -1");
    }

    /**
     * After moving forward two segments of {@code "a.b.c"} the iterator is
     * positioned on the second segment {@code "b"}.  A call to {@code previous()}
     * should move the cursor to the dot preceding {@code "b"} (position 1),
     * {@code hasPrevious()} must be true and {@code getPreviousSegment()} should
     * return the first segment {@code "a"}.
     */
    @Test
    void previousAfterTwoNextCallsStepsBackToFirstSegment() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToStart();
        // now on segment "a"
        it.next();
        // now on segment "b"
        it.next();
        // At this point getNextSegment() would return "c"
        // step back to start of "b"
        it.previous();
        assertEquals(1, it.getPosition(), "Position after previous() should be the index of the dot before 'b'");
        assertTrue(it.hasPrevious(), "hasPrevious() must be true when we are after the first segment");
        assertEquals("a", it.getPreviousSegment(), "The previous segment should be the first one, 'a'");
    }

    /**
     * When the iterator is positioned after the last segment of a multi‑segment
     * name (via {@code goToEnd()}), {@code previous()} must move the cursor to
     * the dot before the last segment, {@code hasPrevious()} true and
     * {@code getPreviousSegment()} returning the penultimate segment.
     */
    @Test
    void previousAfterGoToEndMovesToPenultimateSegment() {
        NameIterator it = new NameIterator("a.b.c");
        // position after the final 'c'
        it.goToEnd();
        // step back to the dot before 'c'
        it.previous();
        assertEquals(3, it.getPosition(), "After previous() from end, position should be the index of the dot before 'c'");
        assertTrue(it.hasPrevious(), "hasPrevious() must be true after stepping back from the end");
        assertEquals("b", it.getPreviousSegment(), "The previous segment should be the middle one, 'b'");
    }

    /**
     * Repeated calls to {@code previous()} must never move the iterator before
     * the virtual start position {@code -1}.  After moving past all three
     * segments of {@code "a.b.c"} and then calling {@code previous()} four times,
     * the iterator should be at {@code -1}, {@code hasPrevious()} false and
     * {@code getPreviousSegment()} must throw {@link NoSuchElementException}.
     */
    @Test
    void previousRepeatedBeyondFirstSegmentStaysAtMinusOne() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToStart();
        // Move past the three segments (position will be after the last character)
        // a
        it.next();
        // b
        it.next();
        // c
        it.next();
        // Now call previous() four times – more than needed to return to start
        // back to dot before c
        it.previous();
        // back to dot before b
        it.previous();
        // back to dot before a
        it.previous();
        // should land at -1
        it.previous();
        assertEquals(-1, it.getPosition(), "After excessive previous() calls the position must be -1");
        assertFalse(it.hasPrevious(), "hasPrevious() must be false when position is -1");
        assertThrows(NoSuchElementException.class, it::getPreviousSegment, "getPreviousSegment() should throw NoSuchElementException when there is no previous segment");
    }

    /**
     * For a single‑segment name the iterator has no preceding segment.
     * After moving to the only segment and invoking {@code previous()},
     * the iterator should be at {@code -1}, {@code hasPrevious()} false and
     * {@code getPreviousSegment()} must throw {@link NoSuchElementException}.
     */
    @Test
    void previousOnSingleSegmentNameBehavesLikeStartMinusOne() {
        NameIterator it = new NameIterator("solo");
        it.goToStart();
        // now on the only segment "solo"
        it.next();
        // step back before the start
        it.previous();
        assertEquals(-1, it.getPosition(), "After previous() on a single‑segment name the position must be -1");
        assertFalse(it.hasPrevious(), "hasPrevious() must be false for a single‑segment name after previous()");
        assertThrows(NoSuchElementException.class, it::getPreviousSegment, "getPreviousSegment() should throw NoSuchElementException when there is no previous segment");
    }

    /**
     * Verify the round‑trip behaviour: {@code goToStart()} → {@code next()}
     * → {@code previous()} should bring the iterator back to the virtual
     * start position {@code -1}.  The iterator must report no previous segment.
     */
    @Test
    void previousAfterNextReturnsToVirtualStart() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToStart();
        // move onto first segment "a"
        it.next();
        // back to virtual start
        it.previous();
        assertEquals(-1, it.getPosition(), "After goToStart(), next(), and previous() the position must be -1");
        assertFalse(it.hasPrevious(), "hasPrevious() must be false after the round‑trip");
        assertThrows(NoSuchElementException.class, it::getPreviousSegment, "getPreviousSegment() should throw NoSuchElementException after round‑trip");
    }
}
