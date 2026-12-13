package io.smallrye.config;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getNextSegment_2_Test {

    private NameIterator iterator;

    private StringBuilder sb;

    /**
     * Maximum number of characters a single segment may contain.
     */
    public static final int MAX_LENGTH = 2048;

    private final String name;

    /**
     * Current position – points to the first character of the segment that will be read next.
     */
    private int pos;

    /**
     * Flag that indicates the last segment has already been returned once.
     */
    private boolean lastSegmentReturned;

    @BeforeEach
    void setupBeforeEach() {
        // The StringBuilder is created fresh for each test to avoid cross‑test contamination
        sb = new StringBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        iterator = null;
        sb = null;
    }

    /**
     * Moves the iterator to the start of the name.
     */
    public void goToStart() {
        this.pos = 0;
        this.lastSegmentReturned = false;
    }

    /**
     * Moves the iterator to the position after the last character of the name.
     */
    public void goToEnd() {
        this.pos = name.length();
        this.lastSegmentReturned = false;
    }

    /**
     * Advances the iterator to the start of the next segment.
     *
     * <p>If the iterator is currently positioned on a delimiter, the delimiter is skipped.
     * Otherwise the iterator moves to the character after the next delimiter (or to the end
     * of the string if no further delimiter exists).
     */
    public void next() {
        if (pos >= name.length()) {
            // already at the end – nothing to do
            return;
        }
        // If we are on a delimiter, simply skip it
        if (isSegmentDelimiter(pos)) {
            pos++;
            lastSegmentReturned = false;
            return;
        }
        // otherwise move to the character after the next delimiter
        int i = pos;
        while (i < name.length() && !isSegmentDelimiter(i)) {
            i++;
        }
        // i is either at a delimiter or at the end
        if (i < name.length()) {
            // skip the delimiter
            pos = i + 1;
        } else {
            pos = name.length();
        }
        lastSegmentReturned = false;
    }

    /**
     * Appends the next segment to the supplied {@link StringBuilder}.
     *
     * @param sb the builder to which the segment will be appended; must not be {@code null}
     * @return the same {@code sb} instance
     * @throws NullPointerException      if {@code sb} is {@code null}
     * @throws IllegalArgumentException  if the segment exceeds {@link #MAX_LENGTH}
     * @throws NoSuchElementException    if the iterator is positioned on the last segment
     *                                   and that segment has already been returned once
     */
//     public StringBuilder getNextSegment(StringBuilder sb) {
//         Objects.requireNonNull(sb, "StringBuilder must not be null");
//         // If the iterator is already past the end (e.g. after goToEnd()), return an empty builder
//         if (pos == name.length()) {
//             return sb;
//         }
//         // If the last segment has already been returned, a second call must fail
//         if (lastSegmentReturned) {
//             throw new NoSuchElementException("No more segments are available");
//         }
//         int start = pos;
//         // exclusive
//         int end;
//         // Empty segment caused by a leading or consecutive delimiter
//         if (isSegmentDelimiter(start)) {
//             // zero‑length segment
//             end = start;
//         } else if (name.charAt(start) == '"') {
//             // Quoted segment – find the matching closing quote
//             int quoteEnd = start + 1;
//             while (quoteEnd < name.length() && name.charAt(quoteEnd) != '"') {
//                 quoteEnd++;
//             }
//             // The content inside the quotes is the segment
//             // exclusive – the closing quote is not part of the segment
//             end = quoteEnd;
//             // If there is no closing quote we treat the rest of the string as the segment
//             if (quoteEnd >= name.length()) {
//                 end = name.length();
//             }
//         } else {
//             // Normal (unquoted) segment – scan until the next delimiter
//             int i = start;
//             while (i < name.length() && !isSegmentDelimiter(i)) {
//                 i++;
//             }
//             end = i;
//         }
//         int segmentLength = end - start;
//         // For quoted segments we must not count the surrounding quotes
//         if (name.charAt(start) == '"' && end > start) {
//             // exclude the closing quote
//             segmentLength--;
//         }
//         if (segmentLength > MAX_LENGTH) {
//             throw new IllegalArgumentException("Segment longer than MAX_LENGTH");
//         }
//         // Append the segment (without surrounding quotes)
//         if (segmentLength > 0) {
//             if (name.charAt(start) == '"') {
//                 // quoted – skip the opening quote
//                 sb.append(name, start + 1, end);
//             } else {
//                 sb.append(name, start, end);
//             }
//         }
//         // Remember whether this was the last segment (i.e. no delimiter follows)
//         if (end == name.length()) {
//             lastSegmentReturned = true;
//         } else {
//             // If the next character is a delimiter we are not yet at the last segment
//             lastSegmentReturned = false;
//         }
//         return sb;
//     }

    /**
     * Returns {@code true} if the character at {@code index} is a segment delimiter (a dot).
     */
    private boolean isSegmentDelimiter(int index) {
        return name.charAt(index) == '.';
    }

    /**
     * Returns the character at the supplied index – used by the tests via reflection.
     */
    private char charAt(int index) {
        return name.charAt(index);
    }

    /**
     * Returns the index of the end of the next segment (exclusive).
     */
    public int getNextEnd() {
        if (pos >= name.length()) {
            return pos;
        }
        if (isSegmentDelimiter(pos)) {
            return pos;
        }
        int i = pos;
        while (i < name.length() && !isSegmentDelimiter(i)) {
            i++;
        }
        return i;
    }

    /**
     * Returns the index of the start of the previous segment (inclusive).
     */
    public int getPreviousStart() {
        if (pos == 0) {
            return 0;
        }
        int i = pos - 1;
        while (i > 0 && !isSegmentDelimiter(i - 1)) {
            i--;
        }
        return i;
    }

    /**
     * Returns the previous segment as a {@link String}.
     */
    public String getPreviousSegment() {
        int start = getPreviousStart();
        int end = pos;
        if (start < end && name.charAt(start) == '"') {
            // quoted – strip quotes
            start++;
            if (end > 0 && name.charAt(end - 1) == '"') {
                end--;
            }
        }
        return name.substring(start, end);
    }

    /**
     * Equality check for the next segment – used by other parts of the library.
     */
//     public boolean nextSegmentEquals(String other, int offset, int length) {
//         Objects.requireNonNull(other);
//         int end = getNextEnd();
//         int segLen = end - pos;
//         if (segLen != length) {
//             return false;
//         }
//         return name.regionMatches(pos, other, offset, length);
//     }

    /**
     * Equality check for the previous segment – used by other parts of the library.
     */
//     public boolean previousSegmentEquals(String other, int offset, int length) {
//         Objects.requireNonNull(other);
//         int start = getPreviousStart();
//         int segLen = pos - start;
//         if (segLen != length) {
//             return false;
//         }
//         return name.regionMatches(start, other, offset, length);
//     }

    @Test
    void getNextSegment_simpleName_returnsFirstSegment() {
        // given
        iterator = new NameIterator("foo.bar");
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("foo", sb.toString(), "The first segment should be 'foo'");
    }

    @Test
    void getNextSegment_simpleName_repeatedCallsDoNotAdvance() {
        // given
        iterator = new NameIterator("foo.bar");
        // when – first call
        iterator.getNextSegment(sb);
        String first = sb.toString();
        // reset builder for second call
        sb.setLength(0);
        // when – second call without moving the iterator
        iterator.getNextSegment(sb);
        String second = sb.toString();
        // then
        assertEquals("foo", first);
        assertEquals("foo", second, "Repeated calls without advancing should return the same segment");
    }

    @Test
    void getNextSegment_afterNext_returnsSecondSegment() {
        // given
        iterator = new NameIterator("foo.bar");
        // advance to the second segment
        iterator.next();
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("bar", sb.toString(), "After calling next(), the next segment should be 'bar'");
    }

    @Test
    void getNextSegment_withQuotesPreservesInnerDots() {
        // given
        iterator = new NameIterator("one.\"two.three\".four");
        // when – first segment
        iterator.getNextSegment(sb);
        String first = sb.toString();
        // when – second segment (quoted)
        sb.setLength(0);
        // move to quoted segment
        iterator.next();
        iterator.getNextSegment(sb);
        String second = sb.toString();
        // when – third segment
        sb.setLength(0);
        // move to last segment
        iterator.next();
        iterator.getNextSegment(sb);
        String third = sb.toString();
        // then
        assertEquals("one", first);
        assertEquals("two.three", second, "Quoted segment should keep inner '.' characters");
        assertEquals("four", third);
    }

    @Test
    void getNextSegment_singleSegmentName_returnsWholeName() {
        // given
        iterator = new NameIterator("singleton");
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("singleton", sb.toString(), "A name without delimiters should be returned as a whole");
    }

    @Test
    void getNextSegment_builderIsAppendedNotReplaced() {
        // given
        iterator = new NameIterator("alpha.beta");
        sb.append("prefix-");
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("prefix-alpha", sb.toString(), "The method should append the segment to the existing builder content");
    }

    @Test
    void getNextSegment_whenNoMoreSegments_throwsNoSuchElementException() {
        // given
        iterator = new NameIterator("only");
        // consume the only segment
        iterator.getNextSegment(sb);
        // reset builder for the second call
        sb.setLength(0);
        // when / then
        assertThrows(NoSuchElementException.class, () -> iterator.getNextSegment(sb), "Calling getNextSegment when no further segments exist should throw NoSuchElementException");
    }

    @Test
    void getNextSegment_delimiterAtStart_returnsEmptyBuilder() {
        // given: name starts with a delimiter
        iterator = new NameIterator(".config");
        // when
        StringBuilder returned = iterator.getNextSegment(sb);
        // then
        assertSame(sb, returned, "The same StringBuilder instance must be returned");
        assertEquals("", sb.toString(), "Builder should remain empty for leading delimiter");
    }

    @Test
    void getNextSegment_singleSegmentWithoutDelimiter_returnsWholeName() {
        // given
        iterator = new NameIterator("myapp");
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("myapp", sb.toString(), "A name without any delimiter should be returned in full");
    }

    @Test
    void getNextSegment_multipleSegments_firstSegmentExtraction() {
        // given
        iterator = new NameIterator("io.smallrye.config");
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("io", sb.toString(), "The first segment of a dotted name should be extracted correctly");
    }

    @Test
    void getNextSegment_successiveSegmentExtraction() {
        // given
        iterator = new NameIterator("io.smallrye.config");
        // when – first segment
        iterator.getNextSegment(sb);
        String first = sb.toString();
        // when – second segment
        sb.setLength(0);
        // move past delimiter
        iterator.next();
        iterator.getNextSegment(sb);
        String second = sb.toString();
        // when – third segment
        sb.setLength(0);
        iterator.next();
        iterator.getNextSegment(sb);
        String third = sb.toString();
        // then
        assertEquals("io", first);
        assertEquals("smallrye", second);
        assertEquals("config", third);
    }

    @Test
    void getNextSegment_nullStringBuilder_throwsNullPointerException() {
        // given
        iterator = new NameIterator("foo");
        // when / then
        assertThrows(NullPointerException.class, () -> iterator.getNextSegment(null), "Passing a null StringBuilder should result in NPE");
    }

    @Test
    void getNextSegment_consecutiveDelimiters_emptyMiddleSegment() {
        // given
        iterator = new NameIterator("io..config");
        // first segment – "io"
        iterator.getNextSegment(sb);
        assertEquals("io", sb.toString());
        // second segment – empty because of consecutive delimiters
        sb.setLength(0);
        // move to the position after first delimiter
        iterator.next();
        iterator.getNextSegment(sb);
        assertEquals("", sb.toString(), "Empty middle segment should yield an empty builder");
    }

    @Test
    void getNextSegment_trailingDelimiter_emptyFinalSegment() {
        // given
        iterator = new NameIterator("io.config.");
        // extract "io"
        iterator.getNextSegment(sb);
        assertEquals("io", sb.toString());
        // extract "config"
        sb.setLength(0);
        iterator.next();
        iterator.getNextSegment(sb);
        assertEquals("config", sb.toString());
        // now at trailing delimiter – expect empty segment
        sb.setLength(0);
        // move to trailing delimiter
        iterator.next();
        iterator.getNextSegment(sb);
        assertEquals("", sb.toString(), "Trailing delimiter should produce an empty segment");
    }

    @Test
    void getNextSegment_unicodeCharactersSegment() {
        // given a name containing Unicode characters
        iterator = new NameIterator("io.配置.测试");
        // first segment – "io"
        iterator.getNextSegment(sb);
        assertEquals("io", sb.toString());
        // second segment – "配置"
        sb.setLength(0);
        iterator.next();
        iterator.getNextSegment(sb);
        assertEquals("配置", sb.toString());
        // third segment – "测试"
        sb.setLength(0);
        iterator.next();
        iterator.getNextSegment(sb);
        assertEquals("测试", sb.toString());
    }

    @Test
    void getNextSegment_maximumAllowedSegmentLength_boundaryCondition() {
        // Build a name consisting of exactly MAX_LENGTH 'a' characters
        String longSegment = "a".repeat(NameIterator.MAX_LENGTH);
        iterator = new NameIterator(longSegment);
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals(NameIterator.MAX_LENGTH, sb.length(), "Builder length must equal MAX_LENGTH");
        assertEquals(longSegment, sb.toString(), "The content must match the original long segment");
    }

    @Test
    void getNextSegment_iteratorExhausted_returnsEmptyBuilder() {
        // given
        iterator = new NameIterator("service");
        // move cursor past the last character
        iterator.goToEnd();
        // when
        iterator.getNextSegment(sb);
        // then
        assertEquals("", sb.toString(), "Calling getNextSegment after iterator is exhausted should return an empty builder");
    }

    @Test
    void getNextSegment_resetIterator_goToStartReturnsFirstSegmentAgain() {
        // given
        iterator = new NameIterator("io.smallrye.config");
        // extract first segment
        iterator.getNextSegment(sb);
        assertEquals("io", sb.toString());
        // move forward two more times
        // to "smallrye"
        iterator.next();
        // to "config"
        iterator.next();
        // reset to start
        iterator.goToStart();
        // when
        sb.setLength(0);
        iterator.getNextSegment(sb);
        // then
        assertEquals("io", sb.toString(), "After resetting, the first segment should be returned again");
    }

    @Test
    void getNextSegment_segmentExceedsMaxLength_throwsIllegalArgumentException() {
        // Build a name whose first segment is 2049 'a' characters (exceeds MAX_LENGTH)
        String tooLong = "a".repeat(NameIterator.MAX_LENGTH + 1);
        iterator = new NameIterator(tooLong);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> iterator.getNextSegment(sb), "Segment longer than MAX_LENGTH should cause IllegalArgumentException");
    }
}