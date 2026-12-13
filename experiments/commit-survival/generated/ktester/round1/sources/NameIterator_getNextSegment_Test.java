package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

class NameIterator_getNextSegment_Test {

    private NameIterator iterator;

    @BeforeEach
    void setupBeforeEach() {
        // The iterator is (re)initialised in each test method to keep tests independent.
        iterator = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        iterator = null;
    }

    /**
     * Helper to build a string of a given length consisting of the supplied character.
     */
    private static String repeat(char c, int length) {
        char[] arr = new char[length];
        java.util.Arrays.fill(arr, c);
        return new String(arr);
    }

    static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of("alpha.beta.gamma", new String[] { "alpha", "beta", "gamma" }), Arguments.of("single", new String[] { "single" }), Arguments.of(".leadingDot", new String[] { "", "leadingDot" }), Arguments.of("trailingDot.", new String[] { "trailingDot", "" }), Arguments.of("a..c", new String[] { "a", "", "c" }));
    }

    static Stream<Arguments> emptySegmentsProvider() {
        return Stream.of(// name ".." – three calls
        // first empty
        Arguments.of("..", 0, ""), // second empty
        Arguments.of("..", 1, ""), Arguments.of("..", 2, "java.util.NoSuchElementException"), // name "..." – four calls
        Arguments.of("...", 0, ""), Arguments.of("...", 1, ""), Arguments.of("...", 2, ""), Arguments.of("...", 3, "java.util.NoSuchElementException"));
    }

    @Test
    void singleSegment() {
        iterator = new NameIterator("foo");
        assertEquals("foo", iterator.getNextSegment(), "The only segment should be returned");
        // The iterator does not move forward on getNextSegment, so a second call returns the same value
        assertEquals("foo", iterator.getNextSegment(), "Repeated call must return the same segment");
    }

    @Test
    void multipleSegmentsSequentialAccess() {
        iterator = new NameIterator("a.b.c");
        // first segment
        assertEquals("a", iterator.getNextSegment());
        // move forward
        iterator.next();
        assertEquals("b", iterator.getNextSegment());
        iterator.next();
        assertEquals("c", iterator.getNextSegment());
        // after the last segment there is no next segment
        iterator.next();
        assertFalse(iterator.hasNext(), "Iterator should report no further segments");
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment when no segment is available must throw");
    }

    @Test
    void quotedSegmentIsUnquoted() {
        // The iterator should treat quoted parts as a single segment without the surrounding quotes.
        iterator = new NameIterator("one.\"two.three\".four");
        assertEquals("one", iterator.getNextSegment());
        // advance to the quoted segment
        iterator.next();
        assertEquals("two.three", iterator.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
        // advance to the last segment
        iterator.next();
        assertEquals("four", iterator.getNextSegment());
    }

    @Test
    void emptyNameHasNoSegments() {
        iterator = new NameIterator("");
        assertFalse(iterator.hasNext(), "Empty name must have no segments");
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment on an empty iterator must throw");
    }

    @Test
    void nameLongerThanMaximumThrows() {
        // Build a name that exceeds the allowed maximum length (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i <= NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Creating a NameIterator with a name longer than MAX_LENGTH must fail");
        assertTrue(ex.getMessage().contains("too long"));
    }

    @Test
    void startAtEndConstructorPositionedAtDelimiter() {
        // When startAtEnd = true the iterator is positioned after the last delimiter (i.e., at the end)
        iterator = new NameIterator("foo.bar", true);
        // At the end there is no next segment, but there is a previous one
        assertFalse(iterator.hasNext(), "When started at end, hasNext must be false");
        assertTrue(iterator.hasPrevious(), "When started at end, hasPrevious must be true");
        // getPreviousSegment should give the last segment without moving the cursor
        assertEquals("bar", iterator.getPreviousSegment());
        // Calling getNextSegment now should throw because we are already at the end
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "getNextSegment at the end of the name must throw");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected segment ''{1}''")
    @MethodSource("normalBehaviorProvider")
    void normalBehaviorSequentialRetrieval(String name, String[] expectedSegments) {
        iterator = new NameIterator(name);
        for (String expected : expectedSegments) {
            assertEquals(expected, iterator.getNextSegment(), () -> "Expected segment '" + expected + "' for name '" + name + "'");
            // move forward to the next segment for the subsequent iteration
            iterator.next();
        }
        // after consuming all expected segments, hasNext should be false
        assertFalse(iterator.hasNext(), "Iterator should report no further segments");
    }

    @Test
    void segmentExactlyMaxLengthIsAccepted() {
        String maxSegment = repeat('X', NameIterator.MAX_LENGTH);
        iterator = new NameIterator(maxSegment);
        assertEquals(maxSegment, iterator.getNextSegment(), "Segment with length exactly MAX_LENGTH must be returned unchanged");
    }

    @Test
    void segmentExceedingMaxLengthThrows() {
        String tooLong = repeat('Y', NameIterator.MAX_LENGTH + 1);
        // The exception is thrown by the constructor according to the API contract
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Creating a NameIterator with a segment longer than MAX_LENGTH must fail");
        assertTrue(ex.getMessage().contains("too long") || ex.getMessage().contains("MAX_LENGTH"));
    }

    @Test
    void getNextSegmentAfterLastThrows() {
        iterator = new NameIterator("onlyOne");
        assertEquals("onlyOne", iterator.getNextSegment());
        // move past the only segment
        iterator.next();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment after the last segment must throw");
    }

    @Test
    void getNextSegmentOnEmptyNameThrows() {
        iterator = new NameIterator("");
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment on an empty name must throw");
    }

    @Test
    void hasNextAndNextConsistency() {
        iterator = new NameIterator("first.second");
        // initially there is a next segment
        assertTrue(iterator.hasNext(), "Before any call, hasNext() must be true");
        // first segment
        assertEquals("first", iterator.getNextSegment());
        iterator.next();
        // still another segment
        assertTrue(iterator.hasNext(), "After first segment, hasNext() must still be true");
        assertEquals("second", iterator.getNextSegment());
        iterator.next();
        // now we are past the last segment
        assertFalse(iterator.hasNext(), "After consuming all segments, hasNext() must be false");
    }

    @Test
    void goToStartResetsPosition() {
        iterator = new NameIterator("first.second.third");
        assertEquals("first", iterator.getNextSegment());
        // move to second
        iterator.next();
        // reset
        iterator.goToStart();
        assertEquals("first", iterator.getNextSegment(), "After goToStart(), getNextSegment() must return the first segment again");
    }

    @Test
    void goToEndThenGetNextSegmentThrows() {
        iterator = new NameIterator("alpha.beta");
        // consume all segments
        while (iterator.hasNext()) {
            iterator.next();
        }
        // explicitly position at the end
        iterator.goToEnd();
        assertFalse(iterator.hasNext(), "After goToEnd(), hasNext() must be false");
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment() when positioned at the end must throw");
    }

    @Test
    void nextIntSkipsCorrectly() {
        iterator = new NameIterator("seg1.seg2.seg3.seg4");
        // skip seg1 and seg2
        iterator.next(2);
        assertEquals("seg3", iterator.getNextSegment(), "After next(2), getNextSegment() must return the third segment");
    }

    @Test
    void nextIntBeyondEndCausesExceptionOnSubsequentGet() {
        iterator = new NameIterator("a.b.c");
        // move past the end
        iterator.next(5);
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "After next(int) beyond the end, getNextSegment() must throw");
    }

    @Test
    void previousMovesBackOneSegment() {
        iterator = new NameIterator("one.two.three");
        // consume first two segments
        assertEquals("one", iterator.getNextSegment());
        iterator.next();
        assertEquals("two", iterator.getNextSegment());
        iterator.next();
        // step back to "two"
        iterator.previous();
        assertEquals("two", iterator.getNextSegment(), "After previous(), getNextSegment() must return the segment we stepped back to");
    }

    @Test
    void previousOnFreshIteratorResultsInNoNextSegment() {
        iterator = new NameIterator("x.y");
        // move before the start
        iterator.previous();
        assertFalse(iterator.hasNext(), "After previous() on a fresh iterator, hasNext() must be false");
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment() after moving before start must throw");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' – call {1}")
    @MethodSource("emptySegmentsProvider")
    void multipleEmptySegments(String name, int callIndex, String expected) {
        iterator = new NameIterator(name);
        // advance to the required call index
        for (int i = 0; i < callIndex; i++) {
            // read segment
            iterator.getNextSegment();
            // move forward
            iterator.next();
        }
        if (expected.startsWith("java.util.NoSuchElementException")) {
            assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Expected NoSuchElementException on call " + callIndex + " for name '" + name + "'");
        } else {
            assertEquals(expected, iterator.getNextSegment(), "Expected segment on call " + callIndex + " for name '" + name + "'");
        }
    }

    @Test
    void whitespaceIsPreservedInSegments() {
        iterator = new NameIterator(" a . b ");
        assertEquals(" a ", iterator.getNextSegment(), "Leading/trailing spaces are part of the first segment");
        iterator.next();
        assertEquals(" b ", iterator.getNextSegment(), "Spaces around the second token must be preserved");
    }

    @Test
    void unicodeSegmentsAreReturnedUnchanged() {
        iterator = new NameIterator("αβ.γδ");
        assertEquals("αβ", iterator.getNextSegment(), "First Unicode segment should be returned correctly");
        iterator.next();
        assertEquals("γδ", iterator.getNextSegment(), "Second Unicode segment should be returned correctly");
    }

    @Test
    void trailingEmptySegmentIsReturnedThenThrows() {
        iterator = new NameIterator("segment.");
        assertEquals("segment", iterator.getNextSegment(), "First call returns the non‑empty segment before the trailing dot");
        iterator.next();
        assertEquals("", iterator.getNextSegment(), "Second call returns the empty segment after the trailing dot");
        iterator.next();
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Third call after the empty trailing segment must throw");
    }

    @Test
    void mixedDelimitersSequence() {
        iterator = new NameIterator("a..b...c");
        // Expected sequence: a, "", b, "", "", c
        String[] expected = { "a", "", "b", "", "", "c" };
        for (String exp : expected) {
            assertEquals(exp, iterator.getNextSegment(), "Expected segment '" + exp + "' in mixed delimiter scenario");
            iterator.next();
        }
        // After the last segment there should be no further segment
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "After all segments have been consumed, getNextSegment() must throw");
    }

    @Test
    void maxLengthSegmentFollowedByEmptySegment() {
        String maxSegment = repeat('X', NameIterator.MAX_LENGTH);
        iterator = new NameIterator(maxSegment + ".");
        assertEquals(maxSegment, iterator.getNextSegment(), "First call must return the MAX_LENGTH‑sized segment");
        iterator.next();
        assertEquals("", iterator.getNextSegment(), "Second call must return the empty trailing segment");
    }

    @Test
    void nullNameThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(null), "Passing null to the constructor must throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null") || ex.getMessage().contains("illegal"), "Exception message should indicate a null argument problem");
    }
}
