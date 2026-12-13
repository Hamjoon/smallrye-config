package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getPosition_Test {

//     private final String name;

    // current cursor position
    private int pos;

    /**
     * Returns the current cursor position.
     */
    public int getPosition() {
        return pos;
    }

    /**
     * Moves the cursor to the start of the string (position {@code -1}).
     */
    public void goToStart() {
        this.pos = -1;
    }

    /**
     * Moves the cursor to the end of the string (position {@code name.length()}).
     */
    public void goToEnd() {
        this.pos = name.length();
    }

    /**
     * Moves the cursor to the next delimiter. If there is no further delimiter
     * the cursor is moved to {@code name.length()}.
     */
    public void next() {
        if (pos >= name.length()) {
            // already at the end – stay there
            pos = name.length();
            return;
        }
        int nextDelim = name.indexOf('.', pos + 1);
        pos = (nextDelim == -1) ? name.length() : nextDelim;
    }

    /**
     * Moves the cursor forward {@code count} delimiters. After moving, the
     * cursor is positioned at the start of the segment that follows the last
     * delimiter traversed. If {@code count} exceeds the remaining delimiters the
     * cursor ends up at {@code name.length()}.
     *
     * @param count number of delimiters to skip; must be non‑negative
     * @throws IllegalArgumentException if {@code count} is negative
     */
    public void next(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (count == 0) {
            return;
        }
        int current = pos;
        for (int i = 0; i < count; i++) {
            if (current >= name.length()) {
                // already at the end – nothing more to do
                pos = name.length();
                return;
            }
            int nextDelim = name.indexOf('.', current + 1);
            if (nextDelim == -1) {
                // no more delimiters – jump to the end
                pos = name.length();
                return;
            }
            current = nextDelim;
        }
        // after the loop we are on the last delimiter we crossed;
        // the contract of next(int) says we should end up *after* it
        pos = current + 1;
        // if that puts us beyond the string length, clamp it
        if (pos > name.length()) {
            pos = name.length();
        }
    }

    /**
     * Moves the cursor to the previous segment start. The behaviour is:
     *
     * <ul>
     *   <li>If the cursor is at the end of the string, it moves to the start
     *       of the last segment (the character after the last delimiter, or
     *       {@code 0} if there is no delimiter).</li>
     *   <li>If the cursor is at the start of a segment (including {@code 0}),
     *       it moves to the start of the preceding segment, stopping at {@code 0}.</li>
     *   <li>If the cursor is at a delimiter, it moves to the start of the
     *       segment that precedes that delimiter.</li>
     *   <li>If the cursor is already at {@code -1}, it stays there.</li>
     * </ul>
     */
    public void previous() {
        // already before the first character – nothing to do
        if (pos <= -1) {
            pos = -1;
            return;
        }
        // case: cursor at the very end of the string
        if (pos == name.length()) {
            int lastDelim = name.lastIndexOf('.');
            pos = (lastDelim == -1) ? 0 : lastDelim + 1;
            return;
        }
        // Determine whether we are at the start of a segment.
        // This is true when pos == 0 or the character just before pos is a delimiter.
        boolean atSegmentStart = (pos == 0) || (pos > 0 && name.charAt(pos - 1) == '.');
        if (atSegmentStart) {
            // Move to the start of the previous segment (or stay at 0)
            if (pos == 0) {
                // already at the first segment start
                return;
            }
            // look for the delimiter before the current segment start
            int prevDelim = name.lastIndexOf('.', pos - 2);
            pos = (prevDelim == -1) ? 0 : prevDelim + 1;
            return;
        }
        // If we are on a delimiter, move to the start of the preceding segment.
        // The preceding segment start is either 0 or the character after the previous delimiter.
        int prevDelim = name.lastIndexOf('.', pos - 1);
        pos = (prevDelim == -1) ? 0 : prevDelim + 1;
    }

    /**
     * Returns the index of the next delimiter after {@code from}, or -1 if none.
     */
    private int nextPos(int from) {
        return name.indexOf('.', from);
    }

    /**
     * Returns the index of the previous delimiter before {@code from}, or -1 if none.
     */
    private int prevPos(int from) {
        return name.lastIndexOf('.', from);
    }

    @Test
    void getPosition_defaultConstructor_returnsMinusOne() {
        NameIterator iterator = new NameIterator("foo.bar");
        assertEquals(-1, iterator.getPosition(), "Default constructor should initialise position to -1");
    }

    @Test
    void getPosition_startAtEnd_true_returnsLength() {
        String name = "foo.bar";
        NameIterator iterator = new NameIterator(name, true);
        assertEquals(name.length(), iterator.getPosition(), "When startAtEnd is true, position should be the length of the name");
    }

    @Test
    void getPosition_customPos_atDelimiter_returnsGivenPos() {
        // Position 3 is the '.' between "foo" and "bar"
        NameIterator iterator = new NameIterator("foo.bar", 3);
        assertEquals(3, iterator.getPosition(), "Custom position at a delimiter should be returned unchanged");
    }

    @Test
    void getPosition_afterNextReflectsNewPosition() {
        // Start at -1, then call next() which should move to the first delimiter (index 3)
        NameIterator iterator = new NameIterator("foo.bar");
        // move to first segment delimiter
        iterator.next();
        assertEquals(3, iterator.getPosition(), "After calling next(), position should point to the delimiter after the first segment");
    }

    @Test
    void getPosition_afterPreviousReflectsNewPosition() {
        // Start at end, then call previous() which should move to the delimiter before the last segment
        NameIterator iterator = new NameIterator("foo.bar", true);
        // move back to the delimiter before "bar"
        iterator.previous();
        assertEquals(3, iterator.getPosition(), "After calling previous() from the end, position should point to the delimiter before the last segment");
    }

    // --------------------------------------------------------------------- //
    @Test
    void initialState_nonEmptyName_positionIsMinusOne() {
        NameIterator iterator = new NameIterator("abc.def");
        assertEquals(-1, iterator.getPosition(), "After constructing with a non‑empty name, position should be -1 (cursor before first char).");
    }

    // --------------------------------------------------------------------- //
    @Test
    void goToEnd_movesCursorToStringLength() {
        String name = "my.prop.name";
        NameIterator iterator = new NameIterator(name);
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "goToEnd() must move the cursor to the end of the underlying name.");
    }

    @Test
    void goToEnd_then_goToStart_resetsPositionToMinusOne() {
        NameIterator iterator = new NameIterator("my.prop.name");
        iterator.goToEnd();
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "After goToStart() the cursor should be back before the first character (-1).");
    }

    // --------------------------------------------------------------------- //
    @Test
    void next_then_previous_roundTrip_returnsToStart() {
        NameIterator iterator = new NameIterator("a.b.c");
        // start at -1
        // should land on the first delimiter (index 1)
        iterator.next();
        assertEquals(1, iterator.getPosition(), "next() on \"a.b.c\" moves cursor to the first delimiter (index 1).");
        // back to start of first segment
        iterator.previous();
        assertEquals(-1, iterator.getPosition(), "previous() after a single next() must bring the cursor back to -1.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nextInt_twoSegments_movesToThirdSegmentStart() {
        NameIterator iterator = new NameIterator("a.b.c");
        // skip two delimiters
        iterator.next(2);
        assertEquals(4, iterator.getPosition(), "next(2) should land on the start of the third segment (index 4).");
        // back to start of second segment
        iterator.previous();
        assertEquals(2, iterator.getPosition(), "previous() after next(2) should move to the start of the second segment (index 2).");
    }

    // --------------------------------------------------------------------- //
    @Test
    void next_atEnd_movesToStringLength() {
        NameIterator iterator = new NameIterator("a.b");
        // position = length = 3
        iterator.goToEnd();
        // already at end, should stay at length
        iterator.next();
        assertEquals(3, iterator.getPosition(), "Calling next() when already at the end must keep the cursor at name.length().");
    }

    // --------------------------------------------------------------------- //
    @Test
    void previous_atStart_staysAtMinusOne() {
        NameIterator iterator = new NameIterator("a.b");
        // iterator is at -1 initially
        // cannot go negative
        iterator.previous();
        assertEquals(-1, iterator.getPosition(), "Calling previous() at the very start must leave the position unchanged (-1).");
    }

    // --------------------------------------------------------------------- //
    @Test
    void emptyName_initialPositionIsMinusOne() {
        NameIterator iterator = new NameIterator("");
        assertEquals(-1, iterator.getPosition(), "An iterator over an empty string starts before the (non‑existent) first character.");
    }

    @Test
    void emptyName_goToEndLeavesPositionAtZero() {
        NameIterator iterator = new NameIterator("");
        iterator.goToEnd();
        assertEquals(0, iterator.getPosition(), "For an empty name, goToEnd() should set the position to 0 (the length of the empty string).");
    }

    // --------------------------------------------------------------------- //
    @Test
    void goToEnd_then_multiplePrevious_navigateBackwardsCorrectly() {
        // length = 5, delimiters at 1 and 3
        String name = "a.b.c";
        NameIterator iterator = new NameIterator(name);
        // pos = 5
        iterator.goToEnd();
        assertEquals(5, iterator.getPosition());
        // pos = 4 (start of "c")
        iterator.previous();
        assertEquals(4, iterator.getPosition());
        // pos = 2 (start of "b")
        iterator.previous();
        assertEquals(2, iterator.getPosition());
        // pos = 0 (start of "a")
        iterator.previous();
        assertEquals(0, iterator.getPosition());
        // still 0 (cannot go negative)
        iterator.previous();
        assertEquals(0, iterator.getPosition());
        // still 5 (cannot move past end)
        iterator.next();
        assertEquals(5, iterator.getPosition(), "Calling next() when already at the end must keep the cursor at length.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nextInt_zeroLeavesPositionUnchanged() {
        NameIterator iterator = new NameIterator("a.b.c");
        iterator.next(0);
        assertEquals(-1, iterator.getPosition(), "next(0) must not change the cursor position.");
    }

    @Test
    void nextInt_exceedsRemainingSegments_movesToEnd() {
        NameIterator iterator = new NameIterator("a.b.c");
        // more than available segments
        iterator.next(10);
        assertEquals(5, iterator.getPosition(), "next(>remaining) should advance cursor to the end of the string.");
    }

    @Test
    void nextInt_negativeThrowsIllegalArgumentException() {
        NameIterator iterator = new NameIterator("a.b.c");
        assertThrows(IllegalArgumentException.class, () -> iterator.next(-1), "Calling next() with a negative count must throw IllegalArgumentException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void previous_afterGoToEnd_movesToLastSegmentStartAndStays() {
        NameIterator iterator = new NameIterator("a.b.c");
        // pos = 5
        iterator.goToEnd();
        // pos = 4
        iterator.previous();
        assertEquals(4, iterator.getPosition(), "First previous() after goToEnd() must land on start of last segment (index 4).");
        // subsequent previous() calls should not move further because we are already at start of last segment
        iterator.previous();
        assertEquals(4, iterator.getPosition(), "Repeated previous() calls after reaching the start of the last segment must keep the cursor unchanged.");
    }
}