package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_2_Test {

    static Stream<Arguments> delimiterAtStartProvider() {
        return Stream.of(// empty name, zero‑length other → true
        arguments("", 0, "", 0, 0, true, "Empty iterator name, compare zero‑length other → true"), // empty name, non‑zero length other → false
        arguments("", 0, "anything", 0, 5, false, "Empty iterator name, non‑zero length other → false"));
    }

    static Stream<Arguments> exactMatchNextSegmentProvider() {
        return Stream.of(arguments("mySegment.rest", 0, "mySegment", 0, 9, true, "Exact match of the first segment 'mySegment'"));
    }

    static Stream<Arguments> mismatchBeforeDelimiterProvider() {
        return Stream.of(arguments("mySegment.rest", 0, "mySegmenX", 0, 9, false, "Mismatch on the last character of the first segment"));
    }

    static Stream<Arguments> otherExhaustedBeforeDelimiterProvider() {
        return Stream.of(arguments("shorterSegment", 0, "short", 0, 5, false, "Other string ends while iterator is still inside the same segment"));
    }

    static Stream<Arguments> offsetUsageProvider() {
        return Stream.of(arguments("mySegment.rest", 0, "prefix_mySegment_suffix", 7, 9, true, "Sub‑string matches the first segment"), arguments("mySegment.rest", 0, "prefix_mySegmenX_suffix", 7, 9, false, "Sub‑string differs on the last character"));
    }

    static Stream<Arguments> singleSegmentProvider() {
        return Stream.of(arguments("singleSegment", 0, "singleSegment", 0, 13, true, "Exact match when the whole name is a single segment"), arguments("singleSegment", 0, "singleSegmentExtra", 0, 18, false, "Other string longer than the single segment"));
    }

    static Stream<Arguments> otherExceedsLengthProvider() {
        return Stream.of(arguments("any", 0, "short", 2, 5, StringIndexOutOfBoundsException.class, "Access beyond the end of 'other' should throw StringIndexOutOfBoundsException"));
    }

    static Stream<Arguments> secondSegmentProvider() {
        return Stream.of(arguments("first.second.third", 1, "second", 0, 6, true, "Exact match of the second segment after one next()"), arguments("first.second.third", 1, "seconX", 0, 6, false, "Mismatch on the last character of the second segment"));
    }

    static Stream<Arguments> emptySegmentProvider() {
        return Stream.of(arguments("a..b", 1, "", 0, 0, true, "Zero‑length other matches an empty segment between two dots"));
    }

    static Stream<Arguments> nullOtherProvider() {
        return Stream.of(arguments("any", 0, null, 0, 0, NullPointerException.class, "Calling with null 'other' should throw NullPointerException"));
    }

    /* ----------------------------------------------------------------------
     * Helper method that executes a single test case.
     * ---------------------------------------------------------------------- */
    private void executeTest(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        NameIterator it = new NameIterator(iteratorName);
        for (int i = 0; i < advanceSteps; i++) {
            // advance the iterator as required by the test case
            it.next();
        }
        if (expected instanceof Boolean) {
            boolean result = it.nextSegmentEquals(other, offs, len);
            assertEquals(expected, result, description);
        } else if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> it.nextSegmentEquals(other, offs, len), description);
        } else {
            fail("Invalid expected value in test data: " + expected);
        }
    }

    @Test
    void exactMatchFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        // The iterator starts before the first segment, so the first call checks "foo"
        assertTrue(it.nextSegmentEquals("foo", 0, 3));
    }

    @Test
    void exactMatchSecondSegmentAfterAdvance() {
        NameIterator it = new NameIterator("foo.bar");
        // move to the second segment ("bar")
        it.next();
        assertTrue(it.nextSegmentEquals("bar", 0, 3));
    }

    @Test
    void mismatchDifferentSegment() {
        NameIterator it = new NameIterator("foo.bar");
        // "foo" != "baz"
        assertFalse(it.nextSegmentEquals("baz", 0, 3));
    }

    @Test
    void mismatchShorterLength() {
        NameIterator it = new NameIterator("foo.bar");
        // "foo" has length 3, providing length 2 should fail
        assertFalse(it.nextSegmentEquals("fo", 0, 2));
    }

    @Test
    void mismatchLongerLength() {
        NameIterator it = new NameIterator("foo.bar");
        // Requesting length 5 while the segment is only 3 characters should fail
        assertFalse(it.nextSegmentEquals("fooXX", 0, 5));
    }

    @Test
    void offsetAndLengthMatch() {
        NameIterator it = new NameIterator("foo.bar");
        String other = "xxfooYY";
        // "foo" starts at offset 2 with length 3 inside other
        assertTrue(it.nextSegmentEquals(other, 2, 3));
    }

    @Test
    void quotedSegmentIsHandledCorrectly() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // skip "one"
        it.next();
        // The quoted segment should be returned without the surrounding quotes
        assertTrue(it.nextSegmentEquals("two.three", 0, 9));
    }

    @Test
    void singleSegmentName() {
        NameIterator it = new NameIterator("single");
        assertTrue(it.nextSegmentEquals("single", 0, 6));
        // No further segments – any further call should return false
        // move past the only segment
        it.next();
        assertFalse(it.nextSegmentEquals("anything", 0, 8));
    }

    @Test
    void delimiterStopsComparisonEarly() {
        NameIterator it = new NameIterator("abc.def");
        // Compare against a longer string that contains a delimiter after the matching part
        // The method should stop at the delimiter and return false because the lengths differ
        assertFalse(it.nextSegmentEquals("abc.defg", 0, 7));
    }

    /**
     * Group: Delimiter encountered at the very beginning of the iterator.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("delimiterAtStartProvider")
    void delimiterAtStart(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Exact match of the next segment.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("exactMatchNextSegmentProvider")
    void exactMatchNextSegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Mismatch before reaching a delimiter.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("mismatchBeforeDelimiterProvider")
    void mismatchBeforeDelimiter(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Length of {@code other} is exhausted before a delimiter is found.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("otherExhaustedBeforeDelimiterProvider")
    void otherExhaustedBeforeDelimiter(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Offset usage – compare a sub‑string of {@code other}.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("offsetUsageProvider")
    void offsetUsage(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Single segment without delimiter – exact match.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("singleSegmentProvider")
    void singleSegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Other substring exceeds its length – expect exception.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("otherExceedsLengthProvider")
    void otherExceedsLength(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Iterator positioned at second segment – exact match.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("secondSegmentProvider")
    void secondSegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Empty segment match with zero‑length other.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("emptySegmentProvider")
    void emptySegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }

    /**
     * Group: Null {@code other} – expect NullPointerException.
     */
    @ParameterizedTest(name = "[{index}] {6}")
    @MethodSource("nullOtherProvider")
    void nullOther(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
        executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
    }
}
