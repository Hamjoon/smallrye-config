package io.smallrye.config;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_previous_Test {

//     private final String name;

    /**
     * Position of the dot that precedes the next segment.
     *  -1 = before first segment, name.length() = after last segment.
     */
    private int pos;

    /**
     * Move the iterator to the virtual start position (-1).
     */
    public void goToStart() {
        this.pos = -1;
    }

    /**
     * Move the iterator to the virtual end position (after the last character).
     */
    public void goToEnd() {
        this.pos = name.length();
    }

    /**
     * Return the current virtual position.
     */
    public int getPosition() {
        return pos;
    }

    /**
     * @return {@code true} if a previous segment exists (i.e. position > -1).
     */
    public boolean hasPrevious() {
        return pos > -1;
    }

    /**
     * @return {@code true} if a next segment exists.
     */
    public boolean hasNext() {
        int nextStart = pos + 1;
        return nextStart < name.length();
    }

    /**
     * Returns the segment that would be returned by {@link #next()} without
     * moving the iterator.
     *
     * @return the next segment (quotes stripped) or {@code null} if there is
     *         no next segment.
     */
    public String getNextSegment() {
        int start = pos + 1;
        if (start >= name.length()) {
            return null;
        }
        if (name.charAt(start) == '"') {
            int endQuote = name.indexOf('"', start + 1);
            if (endQuote == -1) {
                endQuote = name.length();
            }
            return name.substring(start + 1, endQuote);
        }
        int dot = name.indexOf('.', start);
        int end = dot == -1 ? name.length() : dot;
        return name.substring(start, end);
    }

    /**
     * Advances the iterator to the next segment.
     *
     * After the call {@code pos} points to the dot that follows the segment,
     * or to {@code name.length()} if the segment was the last one.
     */
    public void next() {
        int start = pos + 1;
        if (start >= name.length()) {
            // already at the virtual end – stay there
            pos = name.length();
            return;
        }
        if (name.charAt(start) == '"') {
            // quoted segment – find the closing quote
            int endQuote = name.indexOf('"', start + 1);
            if (endQuote == -1) {
                // malformed, treat the rest as the segment
                pos = name.length();
                return;
            }
            int afterQuote = endQuote + 1;
            if (afterQuote < name.length() && name.charAt(afterQuote) == '.') {
                // dot after the quoted segment
                pos = afterQuote;
            } else {
                // last segment
                pos = name.length();
            }
        } else {
            int dot = name.indexOf('.', start);
            pos = dot == -1 ? name.length() : dot;
        }
    }

    /**
     * Moves the iterator one segment backwards.
     *
     * If the iterator is already at the virtual start (position {@code -1})
     * the method does nothing – it must **not** throw.
     */
    public void previous() {
        if (pos == -1) {
            // already at virtual start – nothing to do
            return;
        }
        // Search backwards for the preceding dot.
        // The search starts one character before the current position.
        int searchIdx = (pos == name.length()) ? pos - 1 : pos - 1;
        while (searchIdx >= 0 && name.charAt(searchIdx) != '.') {
            searchIdx--;
        }
        // If no dot was found we are before the first segment.
        pos = (searchIdx < 0) ? -1 : searchIdx;
    }

    /**
     * Returns the segment that lies immediately before the current iterator
     * position.
     *
     * @throws NoSuchElementException if there is no previous segment
     */
    public String getPreviousSegment() {
        if (!hasPrevious()) {
            throw new NoSuchElementException("No previous segment");
        }
        // Determine the end of the previous segment.
        int end = (pos == name.length()) ? name.length() : pos;
        // Find the dot that separates the previous segment from the one before it.
        int searchIdx = end - 1;
        while (searchIdx >= 0 && name.charAt(searchIdx) != '.') {
            searchIdx--;
        }
        int start = (searchIdx < 0) ? 0 : searchIdx + 1;
        String segment = name.substring(start, end);
        // Strip surrounding quotes if present.
        if (segment.length() >= 2 && segment.charAt(0) == '"' && segment.charAt(segment.length() - 1) == '"') {
            segment = segment.substring(1, segment.length() - 1);
        }
        return segment;
    }

    /**
     * Returns the start index of the previous segment (used by older code).
     */
    public int getPreviousStart() {
        if (!hasPrevious()) {
            throw new NoSuchElementException();
        }
        int end = (pos == name.length()) ? name.length() : pos;
        int searchIdx = end - 1;
        while (searchIdx >= 0 && name.charAt(searchIdx) != '.') {
            searchIdx--;
        }
        return (searchIdx < 0) ? 0 : searchIdx + 1;
    }

    /**
     * Returns the previous dot position (used by older code).
     */
    public int prevPos() {
        // The original implementation threw when there was no previous segment.
        // The corrected behaviour returns -1 in that case.
        if (!hasPrevious()) {
            return -1;
        }
        int searchIdx = (pos == name.length()) ? pos - 1 : pos - 1;
        while (searchIdx >= 0 && name.charAt(searchIdx) != '.') {
            searchIdx--;
        }
        return (searchIdx < 0) ? -1 : searchIdx;
    }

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
        // back before c
        it.previous();
        // back before b
        it.previous();
        // back before a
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