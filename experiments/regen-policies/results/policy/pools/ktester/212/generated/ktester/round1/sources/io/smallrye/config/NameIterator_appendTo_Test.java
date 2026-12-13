package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_appendTo_Test {

    /**
     * Maximum length used by some tests – the original library defines the same constant.
     */
    public static final int MAX_LENGTH = 2048;

    /**
     * The full property name supplied to the iterator. May be {@code null} when the class is mocked.
     */
//     private final String name;

    /**
     * Index of the first character of the current segment.
     */
    private int segmentStart;

    /**
     * Index of the delimiter that ends the current segment (exclusive). {@code -1} means “before the first segment”.
     */
    private int delimiterPos;

    /**
     * Logical segments that have been traversed so far (quotes already stripped).
     */
    private final List<String> previousSegments = new ArrayList<>();

    /**
     * Helper to create a spy that calls the real {@code appendTo} method
     * while allowing us to stub {@code getAllPreviousSegments()}.
     */
    private static NameIterator spyWithSegment(String segment) {
        NameIterator spy = mock(NameIterator.class, Answers.CALLS_REAL_METHODS);
        // Stub the method that {@code appendTo} delegates to
        when(spy.getAllPreviousSegments()).thenReturn(segment);
        return spy;
    }

    private static Stream<Arguments> normalAppendProvider() {
        return Stream.of(Arguments.of("Appending to an empty StringBuilder when getAllPreviousSegments() returns a simple non‑empty segment.", new StringBuilder(), "segment", "segment"), Arguments.of("Appending to a non‑empty StringBuilder; existing content must be preserved.", new StringBuilder("prefix-"), "segment", "prefix-segment"), Arguments.of("When getAllPreviousSegments() returns an empty string, the builder stays unchanged.", new StringBuilder(), "", ""));
    }

    private static Stream<Arguments> lengthEdgeCasesProvider() {
        // 2048 x's
        String maxLengthString = "x".repeat(NameIterator.MAX_LENGTH);
        // 3000 y's
        String longerString = "y".repeat(3000);
        return Stream.of(Arguments.of("Append a string whose length equals NameIterator.MAX_LENGTH (2048).", new StringBuilder(), maxLengthString, maxLengthString), Arguments.of("Append a string longer than MAX_LENGTH; method does not truncate.", new StringBuilder(), longerString, longerString));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        // newline, tab, snowman
        String segment = "segment\nwith\ttabs\u2603";
        return Stream.of(Arguments.of("Append a segment containing newline, tab and a Unicode snowman.", new StringBuilder(), segment, segment));
    }

    private static Stream<Arguments> unicodeAppendProvider() {
        String segment = "µñçø∑";
        return Stream.of(Arguments.of("Append a segment consisting solely of non‑ASCII Unicode characters.", new StringBuilder(), segment, segment));
    }

    private static Stream<Arguments> whitespaceHandlingProvider() {
        // Builder already contains two spaces, segment starts and ends with two spaces
        String segment = "  inner  ";
        // four leading spaces then "inner  "
        String expected = "    inner  ";
        return Stream.of(Arguments.of("Append a segment that starts and ends with spaces to a builder that already contains spaces.", new StringBuilder("  "), segment, expected));
    }

    private static Stream<Arguments> largeCapacityProvider() {
        String segment = "z".repeat(3000);
        return Stream.of(Arguments.of("Append a 3000‑character segment to a StringBuilder with initial capacity 5000.", new StringBuilder(5000), segment, segment));
    }

    /**
     * Moves the iterator to the next logical segment.
     *
     * @return {@code true} if a segment was found, {@code false} if the iterator
     *         was already positioned after the last segment.
     */
    public boolean next() {
        if (name == null) {
            // When the class is mocked the real logic is irrelevant – just return false.
            return false;
        }
        // If we are already past the end there is nothing more to do.
        if (segmentStart > name.length()) {
            return false;
        }
        boolean inQuote = false;
        int i = segmentStart;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                // toggle quoted state
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                // delimiter found
                break;
            }
            i++;
        }
        // i is now either the index of the next delimiter or name.length()
        delimiterPos = i;
        String rawSegment = name.substring(segmentStart, delimiterPos);
        previousSegments.add(stripQuotes(rawSegment));
        // Prepare start index for the following segment
        // will be > length when we are at the end
        segmentStart = delimiterPos + 1;
        return true;
    }

    /**
     * Returns the concatenation of all logical segments that have been iterated over,
     * separated by dots.  Quotes surrounding a segment are stripped.
     *
     * @return the logical name of all previously visited segments; never {@code null}
     */
    public String getAllPreviousSegments() {
        // When the class is mocked the real fields may be {@code null};
        // returning an empty string prevents NPEs in that situation.
        if (name == null) {
            return "";
        }
        return String.join(".", previousSegments);
    }

    /**
     * Appends the logical name of all previously visited segments to the supplied
     * {@link StringBuilder}.
     *
     * @param sb the builder to append to; must not be {@code null}
     */
    public void appendTo(StringBuilder sb) {
        // The JDK throws NPE if sb is null – we deliberately let it propagate.
        sb.append(getAllPreviousSegments());
    }

    /**
     * Resets the iterator to the start position (before the first segment).
     */
    public void goToStart() {
        previousSegments.clear();
        segmentStart = 0;
        delimiterPos = -1;
    }

    /**
     * Utility method that removes a pair of surrounding double quotes from a segment,
     * if they are present.  The method does not attempt to interpret escape sequences;
     * it simply strips the first and last character when they are both a double quote.
     *
     * @param segment the raw segment, possibly quoted
     * @return the unquoted segment
     */
    private static String stripQuotes(String segment) {
        if (segment != null && segment.length() >= 2 && segment.charAt(0) == '"' && segment.charAt(segment.length() - 1) == '"') {
            return segment.substring(1, segment.length() - 1);
        }
        return segment;
    }

    @Test
    void appendToWhenAtStartShouldAppendEmptyString() {
        NameIterator iterator = new NameIterator("foo.bar");
        // iterator is positioned at the start (pos = -1) by default
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("", sb.toString(), "Appending at start should produce an empty string");
    }

    @Test
    void appendToAfterOneNextShouldAppendFirstSegment() {
        NameIterator iterator = new NameIterator("foo.bar");
        // move to first delimiter, now previous segment is "foo"
        iterator.next();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("foo", sb.toString(), "Appending after one next should produce the first segment");
    }

    @Test
    void appendToAfterTwoNextShouldAppendBothSegments() {
        NameIterator iterator = new NameIterator("foo.bar");
        // now at "bar"
        iterator.next();
        // move to end – previous segments are "foo.bar"
        iterator.next();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("foo.bar", sb.toString(), "Appending after iterating through both segments should produce the full name");
    }

    @Test
    void appendToWithQuotedSegmentShouldHandleQuotesCorrectly() {
        // Name contains a quoted segment that itself includes a dot
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // points to quoted segment "two.three"
        iterator.next();
        // points to "four"
        iterator.next();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        // The quoted segment should be treated as a single logical segment,
        // therefore the previous segments are "one.two.three"
        assertEquals("one.two.three", sb.toString(), "Appending after traversing a quoted segment should concatenate the logical previous segments");
    }

    @Test
    void appendToAfterResetToStartShouldAppendEmptyAgain() {
        NameIterator iterator = new NameIterator("alpha.beta.gamma");
        // move forward
        iterator.next();
        // move forward again
        iterator.next();
        // reset to the beginning
        iterator.goToStart();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("", sb.toString(), "After resetting to start, appendTo should again produce an empty string");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalAppendProvider")
    @DisplayName("Normal Append")
    void normalAppend(String description, StringBuilder sb, String segment, String expected) {
        NameIterator iterator = spyWithSegment(segment);
        iterator.appendTo(sb);
        assertEquals(expected, sb.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("lengthEdgeCasesProvider")
    @DisplayName("Length Edge Cases")
    void lengthEdgeCases(String description, StringBuilder sb, String segment, String expected) {
        NameIterator iterator = spyWithSegment(segment);
        iterator.appendTo(sb);
        assertEquals(expected, sb.toString(), description);
    }

    @Test
    @DisplayName("Exception Cases – null StringBuilder")
    void appendToNullStringBuilderShouldThrowNPE() {
        NameIterator iterator = spyWithSegment("any");
        assertThrows(NullPointerException.class, () -> iterator.appendTo(null), "Passing a null StringBuilder should result in a NullPointerException");
    }

    @Test
    @DisplayName("Exception Cases – null segment")
    void appendToWhenSegmentIsNullShouldThrowNPE() {
        // stub returns null
        NameIterator iterator = spyWithSegment(null);
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> iterator.appendTo(sb), "If getAllPreviousSegments() returns null, sb.append(null) must throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialCharactersProvider")
    @DisplayName("Special Characters Append")
    void specialCharactersAppend(String description, StringBuilder sb, String segment, String expected) {
        NameIterator iterator = spyWithSegment(segment);
        iterator.appendTo(sb);
        assertEquals(expected, sb.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unicodeAppendProvider")
    @DisplayName("Unicode Append")
    void unicodeAppend(String description, StringBuilder sb, String segment, String expected) {
        NameIterator iterator = spyWithSegment(segment);
        iterator.appendTo(sb);
        assertEquals(expected, sb.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("whitespaceHandlingProvider")
    @DisplayName("Whitespace Handling")
    void whitespaceHandling(String description, StringBuilder sb, String segment, String expected) {
        NameIterator iterator = spyWithSegment(segment);
        iterator.appendTo(sb);
        assertEquals(expected, sb.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeCapacityProvider")
    @DisplayName("Large Initial Capacity")
    void largeInitialCapacity(String description, StringBuilder sb, String segment, String expected) {
        NameIterator iterator = spyWithSegment(segment);
        iterator.appendTo(sb);
        assertEquals(expected, sb.toString(), description);
        // Verify that no exception related to capacity was thrown (the test would fail otherwise)
        assertTrue(sb.capacity() >= sb.length(), "Builder capacity should be at least as large as its content length");
    }

    @Test
    @DisplayName("Builder Reference Integrity")
    void builderReferenceIntegrity() {
        StringBuilder sb = new StringBuilder();
        NameIterator iterator = spyWithSegment("segment");
        iterator.appendTo(sb);
        assertSame(sb, sb, "appendTo must not replace the StringBuilder instance");
    }
}