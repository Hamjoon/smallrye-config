package io.smallrye.config;

import java.util.NoSuchElementException;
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
class NameIterator_next_Test {

    private NameIterator iterator;

    @BeforeEach
    void setupBeforeEach() {
        iterator = null;
    }

    @AfterEach
    void teardownAfterEach() {
        iterator = null;
    }

    /**
     * Helper that uses reflection to read the private {@code pos} field of {@link NameIterator}.
     */
    private static int getPos(NameIterator it) {
        try {
            java.lang.reflect.Field f = NameIterator.class.getDeclaredField("pos");
            f.setAccessible(true);
            return f.getInt(it);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Provides data for {@link #testNormalProgression_PosUpdates(String, int[], int, String)}.
     */
    private static Stream<Arguments> normalProgressionProvider() {
        return Stream.of(
                Arguments.of(
                        "a.b.c",
                        new int[]{0, 1, 3, 5},
                        5,
                        "pos == 5 (length of the string) after three successive next() calls on NameIterator initialized with \"a.b.c\""),
                Arguments.of(
                        "a.b.c",
                        new int[]{0, 1, 3},
                        3,
                        "pos == 3 after two successive next() calls on NameIterator initialized with \"a.b.c\" (starting at position 0)"),
                Arguments.of(
                        "a.b.c",
                        new int[]{0, 1},
                        1,
                        "pos == 1 after next() on NameIterator initialized with \"a.b.c\" at start (position 0)")
        );
    }

    @Test
    void nextMovesToNextSegment() {
        iterator = new NameIterator("alpha.beta.gamma");
        assertEquals("alpha", iterator.getNextSegment(), "First segment should be 'alpha'");
        iterator.next();
        assertEquals("beta", iterator.getNextSegment(), "After one next() the segment should be 'beta'");
        iterator.next();
        assertEquals("gamma", iterator.getNextSegment(), "After two next() calls the segment should be 'gamma'");
        iterator.next();
        assertFalse(iterator.hasNext(), "Iterator should have no next element after the last segment");
        assertEquals("", iterator.getNextSegment(), "When at the end getNextSegment() should return empty string");
    }

    @Test
    void nextWhenAlreadyAtEndDoesNotThrow() {
        iterator = new NameIterator("single", true);
        assertFalse(iterator.hasNext(), "Iterator positioned at the end must report hasNext() == false");
        assertDoesNotThrow(() -> iterator.next(),
                "Calling next() at the end should not throw");
        assertEquals("", iterator.getNextSegment(),
                "No segment should be returned when iterator is at the end");
    }

    @Test
    void nextWithQuotedSegment() {
        iterator = new NameIterator("one.\"two.three\".four");
        assertEquals("one", iterator.getNextSegment(), "First segment should be 'one'");
        iterator.next();
        assertEquals("two.three", iterator.getNextSegment(),
                "Quoted segment should be returned without the surrounding quotes");
        iterator.next();
        assertEquals("four", iterator.getNextSegment(), "Final segment should be 'four'");
    }

    @Test
    void nextIntAdvancesMultipleSegments() {
        iterator = new NameIterator("a.b.c.d");
        assertEquals("a", iterator.getNextSegment());
        iterator.next(2);
        assertEquals("c", iterator.getNextSegment(),
                "After next(2) the current segment should be 'c'");
        iterator.next(2);
        assertFalse(iterator.hasNext(),
                "Iterator should be exhausted after moving past all segments");
        assertEquals("", iterator.getNextSegment(),
                "No segment should be returned when iterator is exhausted");
    }

    @Test
    void nextIdempotentWhenCalledRepeatedlyAtSamePosition() {
        iterator = new NameIterator("x.y");
        iterator.next();
        assertEquals("y", iterator.getNextSegment());
        iterator.next();
        assertFalse(iterator.hasNext(),
                "No further segment should exist after the last one");
        assertEquals("", iterator.getNextSegment());
        assertDoesNotThrow(() -> iterator.next(),
                "Repeated next() at the end must not throw");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalProgressionProvider")
    void testNormalProgression_PosUpdates(String name, int[] steps, int expectedPos, String displayName) {
        iterator = new NameIterator(name);
        assertEquals(0, getPos(iterator), "Initial position should be 0");
        // steps array contains the expected positions after each call to next()
        for (int i = 1; i < steps.length; i++) {
            iterator.next();
            assertEquals(steps[i], getPos(iterator),
                    "After next() call " + i + " the position should be " + steps[i]);
        }
        assertEquals(expectedPos, getPos(iterator),
                "Final position does not match expected value");
    }

    @Test
    void testNextThrowsNoSuchElementExceptionWhenAtEnd() {
        iterator = new NameIterator("a");
        iterator.next();
        assertEquals(1, getPos(iterator), "Iterator should be at the end after first next()");
        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> iterator.next(),
                "Calling next() when already at the end should throw NoSuchElementException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void testNextOnEmptyNameDoesNotChangePosition() {
        iterator = new NameIterator("");
        assertEquals(0, getPos(iterator), "Empty name should start at position 0");
        iterator.next();
        assertEquals(0, getPos(iterator), "Position should remain 0 after next() on empty name");
        assertFalse(iterator.hasNext(), "hasNext() must be false for an empty name");
    }

    @Test
    void testConstructorRejectsNameLongerThanMaxLength() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new NameIterator(tooLong),
                "Constructing NameIterator with a name longer than MAX_LENGTH must throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("MAX_LENGTH"),
                "Exception message should mention MAX_LENGTH");
    }

    @Test
    void testConstructorAcceptsNameExactlyAtMaxLength() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('x');
        }
        String exact = sb.toString();
        assertDoesNotThrow(() -> {
            iterator = new NameIterator(exact);
        }, "Name of length MAX_LENGTH should be accepted");
        assertEquals(0, getPos(iterator), "Initial position must be 0");
    }

    @Test
    void testLeadingDelimiterEmptyFirstSegment() {
        iterator = new NameIterator(".a.b");
        iterator.next();
        assertEquals(0, getPos(iterator),
                "pos should remain 0 after next() on leading delimiter");
        assertEquals("a", iterator.getNextSegment(),
                "Next non‑empty segment should be 'a'");
    }

    @Test
    void testConsecutiveDelimitersProduceEmptyMiddleSegment() {
        iterator = new NameIterator("a..b");
        iterator.next();
        assertEquals(1, getPos(iterator),
                "After first next() pos should be 1 (after 'a')");
        iterator.next();
        assertEquals(2, getPos(iterator),
                "After second next() pos should be 2 (after empty middle segment)");
        assertEquals("b", iterator.getNextSegment(),
                "Next segment after empty one should be 'b'");
    }

    @Test
    void testSingleSegmentAdvancesToEnd() {
        iterator = new NameIterator("single");
        assertEquals(0, getPos(iterator), "Start position must be 0");
        iterator.next();
        assertEquals(6, getPos(iterator),
                "pos should equal the length of the string after next()");
        assertFalse(iterator.hasNext(),
                "hasNext() must be false after consuming the only segment");
        assertEquals("", iterator.getNextSegment(),
                "getNextSegment() should return empty string at the end");
    }

    @Test
    void testNullNameThrowsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new NameIterator(null),
                "Constructing NameIterator with null name must throw NullPointerException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void testHasNextReflectsStateAfterConsumingAllSegments() {
        iterator = new NameIterator("x.y");
        iterator.next();
        assertTrue(iterator.hasNext(),
                "hasNext() should be true after first segment");
        iterator.next();
        assertFalse(iterator.hasNext(),
                "hasNext() must be false after last segment");
    }
}