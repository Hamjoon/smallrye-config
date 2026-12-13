package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getPosition_Test {

    private static final String SIMPLE_NAME = "foo.bar";

    private static final String COMPLEX_NAME = "one.\"two.three\".four";

    /**
     * Maximum logical length used by the tests (simulates a hard limit).
     */
    public static final int MAX_LENGTH = 2048;

    /**
     * Creates a fresh iterator positioned at the start (position 0).
     */
    private NameIterator newIterator() {
        return new NameIterator(SIMPLE_NAME);
    }

    /**
     * Provides parameters for {@link #testNextIntSegments(int, int)}.
     */
    private static Stream<Arguments> nextIntProvider() {
        return Stream.of(Arguments.of(5, 5), Arguments.of(0, 0));
    }

    @Test
    void getPosition_initialDefault_isMinusOne() {
        NameIterator iterator = new NameIterator(SIMPLE_NAME);
        assertEquals(-1, iterator.getPosition(),
                "When constructed with the default constructor the position should be -1 (before the first segment)");
    }

    @Test
    void getPosition_initialStartAtEnd_isLength() {
        NameIterator iterator = new NameIterator(SIMPLE_NAME, true);
        assertEquals(SIMPLE_NAME.length(), iterator.getPosition(),
                "When constructed with startAtEnd = true the position should be the length of the name");
    }

    @Test
    void getPosition_initialExplicitDelimiter_isCorrect() {
        // The '.' delimiter in "foo.bar" is at index 3
        NameIterator iterator = new NameIterator(SIMPLE_NAME, 3);
        assertEquals(3, iterator.getPosition(),
                "Explicitly passing a delimiter position should be stored unchanged");
    }

    @Test
    void getPosition_afterNext_isDelimiterPosition() {
        NameIterator iterator = new NameIterator(SIMPLE_NAME);
        // moves to the first delimiter (index 3)
        iterator.next();
        assertEquals(3, iterator.getPosition(),
                "After calling next() the iterator should be positioned on the delimiter after the first segment");
    }

    @Test
    void getPosition_afterNextAndPrevious_returnsToStart() {
        NameIterator iterator = new NameIterator(SIMPLE_NAME);
        // position -> 3
        iterator.next();
        // should move back to -1
        iterator.previous();
        assertEquals(-1, iterator.getPosition(),
                "After moving forward then backward the iterator should return to the start position");
    }

    @Test
    void getPosition_withQuotedSegments_behavesCorrectly() {
        // Name with quoted segment: one."two.three".four
        NameIterator iterator = new NameIterator(COMPLEX_NAME);
        // first segment
        assertEquals("one", iterator.getNextSegment());
        assertEquals(3, iterator.getPosition(),
                "Position after first segment should be at the first dot (index 3)");
        // move to quoted segment
        // moves to the dot before the quoted part
        iterator.next();
        assertEquals("two.three", iterator.getNextSegment(),
                "Quoted segment should be returned without the surrounding quotes");
        // position should now be at the dot after the quoted segment (index 15)
        assertEquals(15, iterator.getPosition(),
                "Position after quoted segment should be at the delimiter following it");
    }

    @Test
    void constructor_invalidDelimiter_throwsException() {
        // Position 2 in "foo.bar" is not a delimiter (character 'o')
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new NameIterator(SIMPLE_NAME, 2));
        assertTrue(ex.getMessage().contains("Position is not located at a delimiter"));
    }

    @Test
    void getPosition_initialPosition_isZero() {
        NameIterator iterator = newIterator();
        assertEquals(0, iterator.getPosition(), "A newly created NameIterator should start at position 0.");
    }

    @Test
    void getPosition_afterNext_isOne() {
        NameIterator iterator = newIterator();
        // advance one segment
        iterator.next();
        assertEquals(1, iterator.getPosition(),
                "After calling next() once the position should be 1.");
    }

    @Test
    void getPosition_afterPrevious_returnsToStart() {
        NameIterator iterator = newIterator();
        // -> 1
        iterator.next();
        // -> 0
        iterator.previous();
        assertEquals(0, iterator.getPosition(),
                "Calling previous() after a single next() should bring the iterator back to 0.");
    }

    @Test
    void getPosition_afterGoToEnd_isMaxLength() {
        NameIterator iterator = newIterator();
        iterator.goToEnd();
        assertEquals(NameIterator.MAX_LENGTH, iterator.getPosition(),
                "goToEnd() must position the iterator at MAX_LENGTH.");
    }

    @Test
    void getPosition_afterGoToStart_isZero() {
        NameIterator iterator = newIterator();
        iterator.goToEnd();
        iterator.goToStart();
        assertEquals(0, iterator.getPosition(),
                "goToStart() must reset the position to 0.");
    }

    @ParameterizedTest
    @MethodSource("nextIntProvider")
    void testNextIntSegments(int segments, int expected) {
        NameIterator iterator = newIterator();
        iterator.next(segments);
        assertEquals(expected, iterator.getPosition(),
                () -> "next(" + segments + ") should move the cursor to position " + expected);
    }

    @Test
    void getPosition_boundary_nextAtEnd_throwsNoSuchElementException() {
        NameIterator iterator = newIterator();
        iterator.goToEnd();
        int before = iterator.getPosition();
        assertThrows(NoSuchElementException.class, iterator::next,
                "Calling next() when already at MAX_LENGTH must throw NoSuchElementException.");
        assertEquals(before, iterator.getPosition(),
                "Position must remain unchanged after the exception.");
    }

    @Test
    void getPosition_boundary_previousAtStart_throwsNoSuchElementException() {
        // position == 0
        NameIterator iterator = newIterator();
        int before = iterator.getPosition();
        assertThrows(NoSuchElementException.class, iterator::previous,
                "Calling previous() at start (position 0) must throw NoSuchElementException.");
        assertEquals(before, iterator.getPosition(),
                "Position must remain unchanged after the exception.");
    }

    @Test
    void getPosition_mixedNavigation_sequence() {
        // start 0
        NameIterator iterator = newIterator();
        // ->1
        iterator.next();
        // ->2
        iterator.next();
        // ->1
        iterator.previous();
        // ->3
        iterator.next(2);
        assertEquals(3, iterator.getPosition(),
                "Sequence next(), next(), previous(), next(2) should end at position 3.");
    }

    @Test
    void getPosition_goToEnd_thenPrevious_isMaxMinusOne() {
        NameIterator iterator = newIterator();
        iterator.goToEnd();
        iterator.previous();
        assertEquals(NameIterator.MAX_LENGTH - 1, iterator.getPosition(),
                "After goToEnd() and one previous() the position should be MAX_LENGTH-1.");
    }

    @Test
    void getPosition_goToEnd_thenPreviousTwice_isMaxMinusTwo() {
        NameIterator iterator = newIterator();
        iterator.goToEnd();
        iterator.previous();
        iterator.previous();
        assertEquals(NameIterator.MAX_LENGTH - 2, iterator.getPosition(),
                "After goToEnd() and two previous() calls the position should be MAX_LENGTH-2.");
    }

    @Test
    void getPosition_nextInt_exceedingMaxLength_throwsIllegalArgumentException() {
        NameIterator iterator = newIterator();
        int before = iterator.getPosition();
        assertThrows(IllegalArgumentException.class, () -> iterator.next(3000),
                "next(3000) exceeds MAX_LENGTH and must throw IllegalArgumentException.");
        assertEquals(before, iterator.getPosition(),
                "Position must stay unchanged after the exception.");
    }

    @Test
    void getPosition_nextInt_negativeSegments_throwsIllegalArgumentException() {
        NameIterator iterator = newIterator();
        int before = iterator.getPosition();
        assertThrows(IllegalArgumentException.class, () -> iterator.next(-5),
                "next(-5) with negative steps must throw IllegalArgumentException.");
        assertEquals(before, iterator.getPosition(),
                "Position must stay unchanged after the exception.");
    }

    @Test
    void getPosition_sequence_nextPreviousNext() {
        NameIterator iterator = newIterator();
        // ->1
        iterator.next();
        // ->0
        iterator.previous();
        // ->1
        iterator.next();
        assertEquals(1, iterator.getPosition(),
                "Sequence next() → previous() → next() should finish at position 1.");
    }

    @Test
    void getPosition_sequence_next10_goToStart_next3() {
        NameIterator iterator = newIterator();
        // ->10
        iterator.next(10);
        // ->0
        iterator.goToStart();
        // ->3
        iterator.next(3);
        assertEquals(3, iterator.getPosition(),
                "After next(10), goToStart(), next(3) the final position must be 3.");
    }

    @Test
    void getPosition_next5_thenPrevious_isFour() {
        NameIterator iterator = newIterator();
        // ->5
        iterator.next(5);
        // ->4
        iterator.previous();
        assertEquals(4, iterator.getPosition(),
                "After next(5) and one previous() the position should be 4.");
    }

    @Test
    void getPosition_next5_thenPreviousTwice_isThree() {
        NameIterator iterator = newIterator();
        // ->5
        iterator.next(5);
        // ->4
        iterator.previous();
        // ->3
        iterator.previous();
        assertEquals(3, iterator.getPosition(),
                "After next(5) and two previous() calls the position should be 3.");
    }

    @Test
    void getPosition_goToStart_thenNextZero_staysZero() {
        NameIterator iterator = newIterator();
        // already at 0
        iterator.goToStart();
        iterator.next(0);
        assertEquals(0, iterator.getPosition(),
                "Calling next(0) after goToStart() must keep the position at 0.");
    }

    @Test
    void getPosition_goToEnd_thenNextInt_throwsNoSuchElementException() {
        NameIterator iterator = newIterator();
        iterator.goToEnd();
        int before = iterator.getPosition();
        assertThrows(NoSuchElementException.class, () -> iterator.next(1),
                "When at MAX_LENGTH, any forward movement (next(1)) must throw NoSuchElementException.");
        assertEquals(before, iterator.getPosition(),
                "Position must remain unchanged after the exception.");
    }
}