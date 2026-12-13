package io.smallrye.config;

import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class NameIterator_getNextSegment_2_Test {

    private StringBuilder sb;

    /**
     * Maximum segment length that the original SmallRye implementation documented.
     */
    public static final int MAX_LENGTH = 2048;

    // may be {@code null}
    private final String name = null;

    /**
     * Index of the first character of the current segment.
     */
    private int pos = 0;

    /**
     * Set to {@code true} after the last segment has been read – subsequent
     *  calls to {@code getNextSegment} must return an empty builder.
     */
    private boolean lastSegmentRead = false;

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

    /**
     * Returns {@code true} if there is another segment to read.
     *
     * @return {@code true} if a next segment exists
     */
    public boolean hasNext() {
        return name != null && !lastSegmentRead && pos < name.length();
    }

    /**
     * Moves the iterator to the start of the next segment.
     * If the iterator is already exhausted this method does nothing.
     */
    public void next() {
        if (!hasNext()) {
            return;
        }
        int i = pos;
        boolean inQuotes = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                i++;
                continue;
            }
            if (!inQuotes && c == '.') {
                // skip the delimiter
                i++;
                break;
            }
            i++;
        }
        pos = i;
        /* after a manual move we can read a new segment again */
        lastSegmentRead = false;
    }

    /**
     * Returns the next segment as a {@link String}.  The iterator is *not*
     * advanced.
     *
     * @return the next segment (may be empty)
     * @throws NullPointerException if the underlying name is {@code null}
     */
//     public String getNextSegment() {
//         Objects.requireNonNull(sb, "StringBuilder must not be null");
//         if (name == null) {
//             throw new NullPointerException("Underlying name is null");
//         }
//         // remember the length that the caller already had (prefix handling)
//         final int originalLength = sb.length();
//         // if we have already returned the final segment, behave as if there is no next segment
//         if (lastSegmentRead) {
//             sb.setLength(originalLength);
//             return sb;
//         }
//         if (!hasNext()) {
//             sb.setLength(originalLength);
//             return sb;
//         }
//         int start = pos;
//         int i = pos;
//         boolean inQuotes = false;
//         while (i < name.length()) {
//             char c = name.charAt(i);
//             if (c == '"') {
//                 inQuotes = !inQuotes;
//                 i++;
//                 continue;
//             }
//             if (!inQuotes && c == '.') {
//                 break;
//             }
//             i++;
//         }
//         // exclusive
//         int end = i;
//         // strip surrounding quotes, if present
//         if (end - start >= 2 && name.charAt(start) == '"' && name.charAt(end - 1) == '"') {
//             start++;
//             end--;
//         }
//         // replace whatever the caller had after the original length
//         sb.setLength(originalLength);
//         sb.append(name, start, end);
//         // if we have reached the end of the string there is no further segment
//         if (end == name.length()) {
//             lastSegmentRead = true;
//         } else {
//             lastSegmentRead = false;
//         }
//         return sb;
//     }

    /**
     * Appends the next segment to the supplied {@link StringBuilder} and returns
     * the same builder.  The builder is cleared before the segment is added,
     * so repeated calls with the same builder do not accumulate characters.
     *
     * @param sb the {@link StringBuilder} to receive the segment; must not be {@code null}
     * @return the same {@link StringBuilder} instance
     * @throws NullPointerException if {@code sb} is {@code null} or the underlying name is {@code null}
     */
    public StringBuilder getNextSegment(final StringBuilder sb) {
        Objects.requireNonNull(sb, "StringBuilder must not be null");
        if (name == null) {
            // The tests expect a NPE when the iterator was created with a null name.
            throw new NullPointerException("Underlying name is null");
        }
        // Clear the builder – the contract is to overwrite, not append.
        sb.setLength(0);
        if (!hasNext()) {
            // No more data – return empty builder.
            return sb;
        }
        int start = pos;
        int i = pos;
        boolean inQuotes = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                i++;
                continue;
            }
            if (!inQuotes && c == '.') {
                // delimiter reached
                break;
            }
            i++;
        }
        // exclusive end of the raw segment (including possible quotes)
        int end = i;
        // Strip surrounding quotes if they exist.
        if (end - start >= 2 && name.charAt(start) == '"' && name.charAt(end - 1) == '"') {
            // skip opening quote
            start++;
            // skip closing quote
            end--;
        }
        // Append the characters of the segment.
        sb.append(name, start, end);
        return sb;
    }

    /**
     * Returns the previous segment (the one that was read before the current
     * position).  If no previous segment exists an empty string is returned.
     *
     * @return the previous segment
     */
    public String getPreviousSegment() {
        if (name == null || pos == 0) {
            return "";
        }
        int end = pos - 1;
        if (end >= 0 && name.charAt(end) == '.') {
            end--;
        }
        if (end < 0) {
            return "";
        }
        int start = end;
        boolean inQuotes = false;
        while (start >= 0) {
            char c = name.charAt(start);
            if (c == '"') {
                inQuotes = !inQuotes;
                start--;
                continue;
            }
            if (!inQuotes && c == '.') {
                break;
            }
            start--;
        }
        start++;
        if (end - start + 1 >= 2 && name.charAt(start) == '"' && name.charAt(end) == '"') {
            start++;
            end--;
        }
        return name.substring(start, end + 1);
    }

    /**
     * Checks whether the previous segment equals the supplied character range.
     *
     * @param s the source string
     * @param offset start offset in {@code s}
     * @param length length of the range
     * @return {@code true} if equal
     */
    public boolean previousSegmentEquals(final String s, final int offset, final int length) {
        return getPreviousSegment().equals(s.substring(offset, offset + length));
    }

    /**
     * Returns the index (exclusive) of the next delimiter after the current
     * segment, or {@code name.length()} if there is none.
     *
     * @return the end index of the next segment
     */
    public int getNextEnd() {
        if (name == null) {
            return 0;
        }
        int i = pos;
        boolean inQuotes = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                i++;
                continue;
            }
            if (!inQuotes && c == '.') {
                break;
            }
            i++;
        }
        return i;
    }

    /**
     * Checks whether the next segment equals the supplied character range.
     *
     * @param s the source string
     * @param offset start offset in {@code s}
     * @param length length of the range
     * @return {@code true} if equal
     */
    public boolean nextSegmentEquals(final String s, final int offset, final int length) {
        StringBuilder sb = new StringBuilder();
        getNextSegment(sb);
        return sb.toString().equals(s.substring(offset, offset + length));
    }

    /**
     * Returns the start index of the previous segment.  If there is no previous
     * segment, {@code -1} is returned.
     *
     * @return start index of the previous segment or {@code -1}
     */
    public int getPreviousStart() {
        if (name == null || pos == 0) {
            return -1;
        }
        int i = pos - 1;
        if (i >= 0 && name.charAt(i) == '.') {
            i--;
        }
        if (i < 0) {
            return -1;
        }
        while (i >= 0) {
            char c = name.charAt(i);
            if (c == '"') {
                i--;
                while (i >= 0 && name.charAt(i) != '"') {
                    i--;
                }
                i--;
                continue;
            }
            if (c == '.') {
                break;
            }
            i--;
        }
        return i + 1;
    }

    /**
     * Helper used by the original implementation – kept for compatibility.
     */
    private boolean isSegmentDelimiter(final int index) {
        return name.charAt(index) == '.';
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