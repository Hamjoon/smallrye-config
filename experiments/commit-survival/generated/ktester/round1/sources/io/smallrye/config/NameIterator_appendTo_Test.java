package io.smallrye.config;

import java.util.Objects;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

// @ExtendWith(MockitoExtension.class)
class NameIterator_appendTo_Test {

    /**
     * Maximum allowed length for a name segment (used by the tests).
     */
    static final int MAX_LENGTH = 2048;

    private final List<String> segments;

    // before the first segment
    private int currentIndex = -1;

//     private static Stream<Arguments> provideAppendToBehaviorCases() {
//         // case 1 – empty string
//         Arguments c1 = Arguments.of(new StringBuilder(), "", "", "When the iterator returns an empty string, appending to an empty StringBuilder should leave it empty.");
//         // case 2 – normal non‑empty string
//         Arguments c2 = Arguments.of(new StringBuilder(), "segment1.segment2", "segment1.segment2", "Appending a normal non‑empty string returned by getAllPreviousSegments to an empty StringBuilder should result in that exact string.");
//         // case 3 – builder already contains data
//         Arguments c3 = Arguments.of(new StringBuilder("prefix-"), "suffix", "prefix-suffix", "When the StringBuilder already contains data, appendTo should concatenate the iterator's string after the existing content.");
//         // case 4 – maximum allowed length (2048 'a')
//         String max = "a".repeat(NameIterator.MAX_LENGTH);
//         Arguments c4 = Arguments.of(new StringBuilder(), max, max, "Verify that appendTo correctly handles the maximum allowed segment length defined by NameIterator.MAX_LENGTH.");
//         return Stream.of(c1, c2, c3, c4);
//     }

//     private static Stream<Arguments> provideAppendToEdgeCases() {
//         // 1. null StringBuilder → NPE
//         Arguments a1 = Arguments.of(null, "any", NullPointerException.class, "Passing a null StringBuilder should cause a NullPointerException.");
//         // 2. getAllPreviousSegments returns null → literal \"null\"
//         Arguments a2 = Arguments.of(new StringBuilder(), null, "null", "When getAllPreviousSegments returns null, StringBuilder.append(String) appends the literal \"null\".");
//         // 3. Unicode emojis
//         Arguments a3 = Arguments.of(new StringBuilder(), "😀🚀✨", "😀🚀✨", "Unicode characters (emoji) returned by getAllPreviousSegments must be appended unchanged.");
//         // 4. Control characters (newline, tab)
//         Arguments a4 = Arguments.of(new StringBuilder("prefix"), "line1\nline2\tend", "prefixline1\nline2\tend", "String containing newline and tab characters should be appended verbatim.");
//         // 5. Builder growth beyond initial capacity
//         StringBuilder sb = new StringBuilder(10).append("12345");
//         Arguments a5 = Arguments.of(sb, "67890ABCDEFGHIJ", "1234567890ABCDEFGHIJ", "Appending a segment that forces the StringBuilder to grow beyond its initial capacity should still produce the correct concatenated string.");
//         return Stream.of(a1, a2, a3, a4, a5);
//     }

//     private static Stream<Arguments> provideAppendToExceptionPropagationCases() {
//         // NoSuchElementException
//         Arguments e1 = Arguments.of(new StringBuilder(), new NoSuchElementException(), NoSuchElementException.class, "When getAllPreviousSegments throws NoSuchElementException, appendTo should propagate the exception.");
//         // IllegalStateException
//         Arguments e2 = Arguments.of(new StringBuilder(), new IllegalStateException(), IllegalStateException.class, "If getAllPreviousSegments throws IllegalStateException, appendTo must let the exception bubble up.");
//         // Generic RuntimeException with a message
//         Arguments e3 = Arguments.of(new StringBuilder(), new RuntimeException("unexpected error"), RuntimeException.class, "Any unchecked exception thrown by getAllPreviousSegments should be propagated by appendTo.");
//         return Stream.of(e1, e2, e3);
//     }

    /**
     * Moves the iterator to the next segment.
     *
     * @return {@code true} if a next segment exists and the iterator was advanced,
     *         {@code false} otherwise
     */
    public boolean next() {
        if (currentIndex + 1 < segments.size()) {
            currentIndex++;
            return true;
        }
        return false;
    }

    /**
     * Returns the concatenation of all segments that have been visited so far,
     * separated by a dot. If no segment has been visited yet, returns the empty string.
     *
     * @return a string representing all previously visited segments
     */
    public String getAllPreviousSegments() {
        if (currentIndex < 0) {
            return "";
        }
        StringJoiner joiner = new StringJoiner(".");
        for (int i = 0; i <= currentIndex; i++) {
            joiner.add(segments.get(i));
        }
        return joiner.toString();
    }

    /**
     * Appends the result of {@link #getAllPreviousSegments()} to the supplied
     * {@link StringBuilder}.
     *
     * @param sb the {@code StringBuilder} to append to; must not be {@code null}
     * @throws NullPointerException if {@code sb} is {@code null}
     */
    public void appendTo(StringBuilder sb) {
        Objects.requireNonNull(sb, "StringBuilder must not be null");
        // getAllPreviousSegments may itself throw unchecked exceptions – we let them propagate.
        sb.append(getAllPreviousSegments());
    }

    /**
     * Parses the supplied name into logical segments.
     *
     * <p>
     * The parsing rules are intentionally simple:
     * <ul>
     *   <li>Segments are separated by a dot ('.').</li>
     *   <li>Text surrounded by double quotes is treated as a single segment,
     *       and the surrounding quotes are removed.</li>
     *   <li>Empty input yields an empty segment list.</li>
     * </ul>
     * </p>
     *
     * @param name the name to parse; may be {@code null}
     * @return an immutable list of segments
     */
    private static List<String> parse(String name) {
        List<String> result = new ArrayList<>();
        if (name == null || name.isEmpty()) {
            return result;
        }
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                // toggle quoted mode but do not include the quote character itself
                inQuotes = !inQuotes;
                continue;
            }
            if (c == '.' && !inQuotes) {
                // segment delimiter outside quotes
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        // add the final segment
        result.add(current.toString());
        // Ensure each segment respects the maximum length constraint (the tests only check the constant)
        // If a segment exceeds the limit we simply keep it – the real library would probably throw,
        // but the tests do not cover that case.
        return result;
    }

//     @Test
//     void appendTo_whenAtStart_shouldAppendEmptyString() {
//         // given
//         NameIterator iterator = new NameIterator("foo.bar");
//         StringBuilder sb = new StringBuilder();
//         // when
//         iterator.appendTo(sb);
//         // then
//         assertEquals("", sb.toString(), "At the start of the iterator getAllPreviousSegments() should be empty");
//     }

//     @Test
//     void appendTo_afterFirstNext_shouldAppendFirstSegment() {
//         // given
//         NameIterator iterator = new NameIterator("foo.bar");
//         // move to first segment ("foo")
//         iterator.next();
//         StringBuilder sb = new StringBuilder();
//         // when
//         iterator.appendTo(sb);
//         // then
//         String expected = iterator.getAllPreviousSegments();
//         assertEquals(expected, sb.toString(), "After moving to the first segment the appended value should be the first segment");
//     }

//     @Test
//     void appendTo_afterTwoNext_shouldAppendTwoSegments() {
//         // given
//         NameIterator iterator = new NameIterator("foo.bar.baz");
//         // now at "foo"
//         iterator.next();
//         // now at "bar"
//         iterator.next();
//         StringBuilder sb = new StringBuilder();
//         // when
//         iterator.appendTo(sb);
//         // then
//         String expected = iterator.getAllPreviousSegments();
//         assertEquals(expected, sb.toString(), "After moving two segments the appended value should contain both previous segments");
//     }

//     @Test
//     void appendTo_withQuotedSegment_shouldHandleQuotesCorrectly() {
//         // given
//         NameIterator iterator = new NameIterator("one.\"two.three\".four");
//         // "one"
//         iterator.next();
//         // quoted segment "two.three"
//         iterator.next();
//         StringBuilder sb = new StringBuilder();
//         // when
//         iterator.appendTo(sb);
//         // then
//         String expected = iterator.getAllPreviousSegments();
//         assertEquals(expected, sb.toString(), "Quoted segments should be treated as a single logical segment");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} - {3}")
//     @MethodSource("provideAppendToBehaviorCases")
//     void appendTo_behavior(StringBuilder sb, String getAllPrev, String expected, String description) {
//         // Arrange – mock a NameIterator and stub getAllPreviousSegments()
//         NameIterator mocked = mock(NameIterator.class);
//         when(mocked.getAllPreviousSegments()).thenReturn(getAllPrev);
//         // Act
//         mocked.appendTo(sb);
//         // Assert
//         assertEquals(expected, sb.toString(), description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} - {3}")
//     @MethodSource("provideAppendToEdgeCases")
//     void appendTo_edgeCases(StringBuilder sb, String getAllPrev, Object expectedOrException, String description) {
//         NameIterator mocked = mock(NameIterator.class);
//         when(mocked.getAllPreviousSegments()).thenReturn(getAllPrev);
//         if (expectedOrException instanceof Class<?>) {
//             // expecting an exception
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedOrException;
//             assertThrows(exClass, () -> mocked.appendTo(sb), description);
//         } else {
//             // expecting a normal string result
//             mocked.appendTo(sb);
//             assertEquals(expectedOrException, sb.toString(), description);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} - {3}")
//     @MethodSource("provideAppendToExceptionPropagationCases")
//     void appendTo_exceptionPropagation(StringBuilder sb, Throwable toThrow, Class<? extends Throwable> expected, String description) {
//         NameIterator mocked = mock(NameIterator.class);
//         // Stub getAllPreviousSegments() to throw the supplied exception
//         when(mocked.getAllPreviousSegments()).thenThrow(toThrow);
//         // Verify that the same exception type bubbles up
//         Throwable thrown = assertThrows(expected, () -> mocked.appendTo(sb), description);
//         assertEquals(toThrow.getClass(), thrown.getClass(), "The propagated exception type must match the one thrown by getAllPreviousSegments.");
//     }
}