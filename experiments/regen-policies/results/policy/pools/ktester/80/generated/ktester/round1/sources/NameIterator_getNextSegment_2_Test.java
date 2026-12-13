package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class NameIterator_getNextSegment_2_Test {

    private StringBuilder sb;

    @BeforeEach
    void setupBeforeEach() {
        sb = new StringBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        sb = null;
    }

    private static Stream<Arguments> multipleSequentialCallsProvider() {
        // First call -> alpha, second call (after next()) -> beta
        return Stream.of(Arguments.of(0, "alpha.beta", "alpha"), Arguments.of(1, "alpha.beta", "beta"));
    }

    @Test
    void getNextSegmentDoesNotAdvanceIterator() {
        NameIterator iterator = new NameIterator("foo.bar");
        // First call – should append the first segment.
        StringBuilder returned = iterator.getNextSegment(sb);
        assertSame(sb, returned, "The method must return the supplied StringBuilder");
        assertEquals("foo", sb.toString(), "First segment should be 'foo'");
        // The iterator must still be positioned at the beginning.
        assertEquals("foo", iterator.getNextSegment(), "Calling getNextSegment() again must return the same segment");
        // After an explicit move, the next segment is returned.
        iterator.next();
        // reuse the same builder
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("bar", sb.toString(), "After moving forward the next segment should be 'bar'");
    }

    @Test
    void getNextSegmentHandlesQuotedSegments() {
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // Segment 1
        iterator.getNextSegment(sb);
        assertEquals("one", sb.toString(), "First segment should be 'one'");
        // Move to quoted segment
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("two.three", sb.toString(), "Quoted segment should be stripped of surrounding quotes");
        // Move to last segment
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("four", sb.toString(), "Last segment should be 'four'");
    }

    @Test
    void getNextSegmentOnEmptyNameReturnsEmptyBuilder() {
        NameIterator iterator = new NameIterator("");
        // No characters to read – the builder must stay empty.
        iterator.getNextSegment(sb);
        assertEquals(0, sb.length(), "Builder should remain empty for an empty name");
        assertFalse(iterator.hasNext(), "Iterator should report no next segment for an empty name");
    }

    @Test
    void getNextSegmentBuilderCanBeReusedAcrossCalls() {
        NameIterator iterator = new NameIterator("a.b.c");
        // First segment
        iterator.getNextSegment(sb);
        assertEquals("a", sb.toString());
        // Reuse the same builder without clearing – it should be overwritten, not appended.
        iterator.getNextSegment(sb);
        assertEquals("a", sb.toString(), "Builder should be overwritten, not accumulate characters");
        // Advance and reuse again
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("b", sb.toString());
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("c", sb.toString());
    }

    // -----------------------------------------------------------------
    @Test
    void firstSegmentExtraction() {
        NameIterator iterator = new NameIterator("alpha.beta.gamma");
        StringBuilder result = iterator.getNextSegment(sb);
        assertSame(sb, result, "Returned builder must be the same instance");
        assertEquals("alpha", sb.toString(), "First segment should be 'alpha'");
    }

    // -----------------------------------------------------------------
    @Test
    void delimiterAtStartReturnsEmptyBuilder() {
        NameIterator iterator = new NameIterator(".beta");
        iterator.getNextSegment(sb);
        assertEquals(0, sb.length(), "Builder must stay empty when name starts with a delimiter");
        // iterator should still be positioned at the start of the empty segment
        assertEquals("", iterator.getNextSegment(), "Subsequent call should still return empty segment");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] call {0}")
    @MethodSource("multipleSequentialCallsProvider")
    void multipleSequentialCalls(int callIndex, String name, String expected) {
        NameIterator iterator = new NameIterator(name);
        // Advance iterator to the appropriate position before the call
        for (int i = 0; i < callIndex; i++) {
            iterator.next();
        }
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals(expected, sb.toString(), () -> "Call " + callIndex + " on '" + name + "' should produce '" + expected + "'");
    }

    // -----------------------------------------------------------------
    @Test
    void singleSegmentNoDelimiter() {
        NameIterator iterator = new NameIterator("single");
        iterator.getNextSegment(sb);
        assertEquals("single", sb.toString(), "Whole name should be returned as a single segment");
    }

    // -----------------------------------------------------------------
    @Test
    void maximumAllowedSegmentLength() {
        StringBuilder longSegment = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            longSegment.append('a');
        }
        NameIterator iterator = new NameIterator(longSegment.toString());
        iterator.getNextSegment(sb);
        assertEquals(NameIterator.MAX_LENGTH, sb.length(), "Builder length must equal MAX_LENGTH");
        assertTrue(sb.toString().chars().allMatch(ch -> ch == 'a'), "All characters must be 'a'");
    }

    // -----------------------------------------------------------------
    @Test
    void emptyNameStringReturnsEmptyBuilder() {
        NameIterator iterator = new NameIterator("");
        iterator.getNextSegment(sb);
        assertEquals(0, sb.length(), "Builder should stay empty for empty name");
    }

    // -----------------------------------------------------------------
    @Test
    void consecutiveDelimitersFirstEmptySegment() {
        NameIterator iterator = new NameIterator("alpha..beta");
        // First segment: "alpha"
        iterator.getNextSegment(sb);
        assertEquals("alpha", sb.toString());
        // Move to the empty segment between the two dots
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("", sb.toString(), "Empty segment between consecutive delimiters should be empty");
    }

    @Test
    void consecutiveDelimitersSecondNonEmptySegment() {
        NameIterator iterator = new NameIterator("alpha..beta");
        // Skip first segment and empty segment
        // after "alpha"
        iterator.next();
        // after empty segment
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("beta", sb.toString(), "Following segment after consecutive delimiters should be 'beta'");
    }

    // -----------------------------------------------------------------
    @Test
    void trailingDelimiterSegments() {
        NameIterator iterator = new NameIterator("alpha.beta.");
        // 1st segment
        iterator.getNextSegment(sb);
        assertEquals("alpha", sb.toString());
        // 2nd segment
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("beta", sb.toString());
        // 3rd call – after trailing delimiter – should return empty builder
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals(0, sb.length(), "Builder must stay empty after trailing delimiter");
    }

    // -----------------------------------------------------------------
    @Test
    void prefilledStringBuilderAppendsSegment() {
        sb.append("prefix-");
        NameIterator iterator = new NameIterator("alpha");
        iterator.getNextSegment(sb);
        assertEquals("prefix-alpha", sb.toString(), "Segment should be appended to the pre‑filled builder");
    }

    // -----------------------------------------------------------------
    @Test
    void nullStringBuilderThrowsNPE() {
        NameIterator iterator = new NameIterator("anything");
        assertThrows(NullPointerException.class, () -> iterator.getNextSegment(null), "Passing null StringBuilder must throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void segmentExceedingMaxLengthIsFullyRead() {
        int length = 3000;
        StringBuilder longSegment = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            longSegment.append('a');
        }
        NameIterator iterator = new NameIterator(longSegment.toString());
        iterator.getNextSegment(sb);
        assertEquals(length, sb.length(), "Segment longer than MAX_LENGTH must be fully read");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorExhaustedReturnsUnchangedBuilder() {
        NameIterator iterator = new NameIterator("alpha");
        // consumes the only segment
        iterator.getNextSegment(sb);
        assertEquals("alpha", sb.toString());
        // Subsequent call – no more segments
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals(0, sb.length(), "When iterator is exhausted, builder must remain unchanged (empty)");
    }

    // -----------------------------------------------------------------
    @Test
    void unicodeSegmentIsReturnedCorrectly() {
        NameIterator iterator = new NameIterator("αβγ.δεζ");
        iterator.getNextSegment(sb);
        assertEquals("αβγ", sb.toString(), "Unicode first segment should be returned correctly");
    }

    // -----------------------------------------------------------------
    @Test
    void nullUnderlyingNameThrowsNPE() {
        // The constructor is expected to accept null and later cause NPE on usage.
        NameIterator iterator = new NameIterator((String) null);
        assertThrows(NullPointerException.class, () -> iterator.getNextSegment(sb), "Creating iterator with null name should result in NullPointerException when used");
    }
}
