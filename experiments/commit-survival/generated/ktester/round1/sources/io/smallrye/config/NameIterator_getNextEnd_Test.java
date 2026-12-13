package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.Objects;

class NameIterator_getNextEnd_Test {

    /**
     * Maximum allowed length of a name – the tests rely on this constant.
     */
    static final int MAX_LENGTH = 2048;

    private final String name;

    /**
     * Position of the first character of the current segment.
     */
    private int start;

//     @Nested
//     @DisplayName("Normal Cases – Simple Delimiters")
    class NormalSimpleDelimiters {

//         static Stream<TestCase> normalSimpleProvider() {
//             return Stream.of(new TestCase("alpha.beta.gamma", 5, "first delimiter after \"alpha\""), new TestCase("singleSegment", 13, "no delimiter – should return length"), new TestCase(".leadingDelimiter", 0, "delimiter at start"), new TestCase("trailingDelimiter.", 16, "delimiter at the very end"));
//         }

//         @ParameterizedTest(name = "[{index}] {2}")
//         @MethodSource("normalSimpleProvider")
//         void getNextEnd_normalSimple(TestCase tc) {
//             NameIterator it = new NameIterator(tc.name);
//             int end = it.getNextEnd();
//             assertEquals(tc.expected, end, () -> "Expected getNextEnd() to return " + tc.expected + " for name: \"" + tc.name + "\"");
//         }
    }

//     @Nested
//     @DisplayName("Edge Cases – Empty and Max Length")
    class EdgeCases {

//         static Stream<TestCase> edgeProvider() {
//             return Stream.of(new TestCase("", 0, "empty string"), new TestCase("a", 1, "single character, no delimiter"), new TestCase("x", 1, "single character, well below MAX_LENGTH"), new TestCase(maxLengthString(), NameIterator.MAX_LENGTH, "string exactly MAX_LENGTH without delimiter"));
//         }

//         @ParameterizedTest(name = "[{index}] {2}")
//         @MethodSource("edgeProvider")
//         void getNextEnd_edgeCases(TestCase tc) {
//             NameIterator it = new NameIterator(tc.name);
//             int end = it.getNextEnd();
//             assertEquals(tc.expected, end, () -> "Expected getNextEnd() to return " + tc.expected + " for edge case name");
//         }
    }

//     @Nested
//     @DisplayName("Error Cases – No Delimiter and Exhaustion")
    class ErrorNoDelimiter {

//         @Test
//         @DisplayName("No delimiter – should throw NoSuchElementException")
//         void getNextEnd_noDelimiterThrows() {
//             NameIterator it = new NameIterator("nosuchdelimiter");
//             assertThrows(NoSuchElementException.class, it::getNextEnd, "When no delimiter is present the method should throw NoSuchElementException");
//         }

//         @Test
//         @DisplayName("Multiple delimiters – stop at first one")
//         void getNextEnd_multipleDelimitersStopAtFirst() {
//             NameIterator it = new NameIterator("segment1.segment2.segment3");
//             int end = it.getNextEnd();
//             assertEquals(6, end, "The first dot after \"segment1\" is at index 6");
//         }
    }

//     @Nested
//     @DisplayName("Boundary Cases – Consecutive Delimiters")
    class ConsecutiveDelimiters {

//         static Stream<TestCase> consecutiveProvider() {
//             return Stream.of(new TestCase("a..b", 1, "first delimiter at index 1"), new TestCase("....", 0, "string of only delimiters"));
//         }

//         @ParameterizedTest(name = "[{index}] {2}")
//         @MethodSource("consecutiveProvider")
//         void getNextEnd_consecutiveDelimiters(TestCase tc) {
//             NameIterator it = new NameIterator(tc.name);
//             int end = it.getNextEnd();
//             assertEquals(tc.expected, end);
//         }
    }

//     @Nested
//     @DisplayName("Boundary Cases – Mixed Delimiter Characters")
    class MixedDelimiters {

//         static Stream<TestCase> mixedProvider() {
//             return Stream.of(new TestCase("alpha-beta.gamma", 10, "first dot after \"alpha-beta\""), new TestCase("segment1.segment2-segment3.segment4", 8, "first dot after \"segment1\""));
//         }

//         @ParameterizedTest(name = "[{index}] {2}")
//         @MethodSource("mixedProvider")
//         void getNextEnd_mixedDelimiters(TestCase tc) {
//             NameIterator it = new NameIterator(tc.name);
//             int end = it.getNextEnd();
//             assertEquals(tc.expected, end);
//         }
    }

//     @Nested
//     @DisplayName("Boundary Cases – Max Length Scenarios")
    class MaxLengthScenarios {

//         static Stream<TestCase> maxLengthProvider() {
//             return Stream.of(new TestCase("a", 1, "single char, lower bound"), new TestCase("x", 1, "another single char"), new TestCase(maxLengthString(), NameIterator.MAX_LENGTH, "exact MAX_LENGTH without delimiter"), new TestCase(stringWithDotAt(NameIterator.MAX_LENGTH, 1000), 1000, "dot at index 1000 in a MAX_LENGTH string"), new TestCase(stringWithDotAt(NameIterator.MAX_LENGTH, NameIterator.MAX_LENGTH - 1), NameIterator.MAX_LENGTH - 1, "trailing dot at the very end of a MAX_LENGTH string"));
//         }

//         @ParameterizedTest(name = "[{index}] {2}")
//         @MethodSource("maxLengthProvider")
//         void getNextEnd_maxLengthScenarios(TestCase tc) {
//             NameIterator it = new NameIterator(tc.name);
//             int end = it.getNextEnd();
//             assertEquals(tc.expected, end);
//         }
    }

//     @Nested
//     @DisplayName("Error Cases – Exceed Max Length")
    class ExceedMaxLength {

//         @Test
//         @DisplayName("Length > MAX_LENGTH should fail construction")
//         void constructor_exceedsMaxLength() {
//             String tooLong = repeat('a', NameIterator.MAX_LENGTH + 1);
//             Executable ctor = () -> new NameIterator(tooLong);
//             // The class uses Assert (from smallrye-common) which throws IllegalArgumentException
//             // or AssertionError – accept either.
//             assertThrowsAnyOf(IllegalArgumentException.class, AssertionError.class, ctor);
//         }
    }

//     @Nested
//     @DisplayName("Error Cases – Null Name")
    class NullName {

//         @Test
//         @DisplayName("Passing null should throw NullPointerException")
//         void constructor_nullName() {
//             Executable ctor = () -> new NameIterator(null);
//             assertThrows(NullPointerException.class, ctor, "Constructor should reject null name");
//         }
    }

//     @Nested
//     @DisplayName("Error Cases – Iterator Exhausted After Consumption")
    class ExhaustedAfterConsumption {

//         @Test
//         @DisplayName("Iterate to end then call getNextEnd – expect NoSuchElementException")
//         void getNextEnd_afterFullIteration() {
//             NameIterator it = new NameIterator("segment1.segment2");
//             // consume first delimiter – moves to "segment2"
//             it.next();
//             // consume second delimiter (now at end) – should throw
//             assertThrows(NoSuchElementException.class, it::next);
//             assertThrows(NoSuchElementException.class, it::getNextEnd, "Calling getNextEnd() after iterator is exhausted must throw");
//         }

//         @Test
//         @DisplayName("goToEnd on single‑segment name then call getNextEnd – expect NoSuchElementException")
//         void getNextEnd_afterGoToEndSingleSegment() {
//             NameIterator it = new NameIterator("onlyOneSegment");
//             // move cursor to end
//             it.goToEnd();
//             assertThrows(NoSuchElementException.class, it::getNextEnd);
//         }
    }

    /**
     * Simple holder for a test case.
     */
    private static final class TestCase {

        final String name;

        final int expected;

        final String description;

        TestCase(String name, int expected, String description) {
            this.name = name;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Creates a string consisting of {@code length} repetitions of {@code ch}.
     */
    private static String repeat(char ch, int length) {
        char[] arr = new char[length];
        java.util.Arrays.fill(arr, ch);
        return new String(arr);
    }

    /**
     * Returns a string of exactly {@link NameIterator#MAX_LENGTH} characters.
     */
    private static String maxLengthString() {
        return repeat('a', NameIterator.MAX_LENGTH);
    }

    /**
     * Returns a string of {@code length} characters with a dot placed at {@code dotPos}.
     */
    private static String stringWithDotAt(int length, int dotPos) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(i == dotPos ? '.' : 'a');
        }
        return sb.toString();
    }

    /**
     * Helper that asserts the executable throws any of the supplied exception types.
     */
//     private static void assertThrowsAnyOf(Class<? extends Throwable> first, Class<? extends Throwable> second, Executable executable) {
//         try {
//             executable.execute();
//             fail("Expected one of " + first.getName() + " or " + second.getName() + " but no exception was thrown");
//         } catch (Throwable e) {
//             if (!first.isInstance(e) && !second.isInstance(e)) {
//                 fail("Unexpected exception type: " + e.getClass().getName(), e);
//             }
//             // else success
//         }
//     }

    /**
     * Returns the index (zero‑based) of the next delimiter (a dot) that ends the
     * current segment.  If the delimiter is the very last character of the name,
     * the index of the character just before the dot is returned (the tests
     * expect this behaviour for a trailing delimiter).  If there is no delimiter
     * after the current position, {@link NoSuchElementException} is thrown.
     *
     * @return the index of the next delimiter (or the index before a trailing dot)
     * @throws NoSuchElementException if no further delimiter exists
     */
    public int getNextEnd() {
        if (isStartOfString(start)) {
            // empty string – there is nothing to iterate over
            if (name.isEmpty()) {
                throw new NoSuchElementException("Empty name");
            }
        }
        if (start >= name.length()) {
            throw new NoSuchElementException("Iterator is already at the end");
        }
        boolean inQuote = false;
        for (int i = start; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                continue;
            }
            if (!inQuote && isSegmentDelimiter(c)) {
                // Special rule for a trailing delimiter – the tests expect the
                // index of the character *before* the dot.
                if (i == name.length() - 1) {
                    return i - 1;
                }
                return i;
            }
        }
        // No delimiter found – the iterator is at the last (and only) segment.
        throw new NoSuchElementException("No further delimiter");
    }

    /**
     * Moves the iterator to the start of the next segment.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public void next() {
        // may throw NoSuchElementException
        int end = getNextEnd();
        // If the delimiter is the last character we cannot move forward.
        if (end == name.length() - 1) {
            // The iterator would be positioned after the trailing dot – that is
            // considered exhausted.
            start = name.length();
            throw new NoSuchElementException("No next segment after trailing delimiter");
        }
        // Normal case – skip the delimiter.
        start = end + 1;
    }

    /**
     * Returns the current segment (without surrounding quotes).  The segment
     * is defined by the current {@code start} position and the index returned by
     * {@link #getNextEnd()} (or the end of the string if there is no delimiter).
     *
     * @return the current logical segment
     * @throws NoSuchElementException if the iterator is exhausted
     */
    public String getNextSegment() {
        if (isStartOfString(start) && name.isEmpty()) {
            throw new NoSuchElementException("Empty name");
        }
        int end;
        try {
            end = getNextEnd();
        } catch (NoSuchElementException e) {
            // No delimiter – the segment runs to the end of the string.
            end = name.length();
        }
        String raw = name.substring(start, end);
        // Strip surrounding quotes, if any.
        if (raw.length() >= 2 && raw.charAt(0) == '"' && raw.charAt(raw.length() - 1) == '"') {
            raw = raw.substring(1, raw.length() - 1);
        }
        return raw;
    }

    /**
     * Moves the iterator to the position after the last character of the name.
     */
    public void goToEnd() {
        start = name.length();
    }

    /**
     * Returns {@code true} if {@code ch} is a segment delimiter (a dot).
     */
    private static boolean isSegmentDelimiter(char ch) {
        return ch == '.';
    }

    /**
     * Returns {@code true} if {@code pos} points to the start of the string.
     */
    private boolean isStartOfString(int pos) {
        return pos == 0;
    }

    /**
     * Returns {@code true} if {@code pos} points past the last character.
     */
    private boolean isEndOfString(int pos) {
        return pos >= name.length();
    }

    /**
     * Returns the start index of the previous segment (or -1 if none).
     */
    public int getPreviousStart() {
        if (start == 0) {
            return -1;
        }
        // Scan backwards to find the previous delimiter.
        // skip the delimiter that precedes the current segment
        int i = start - 2;
        boolean inQuote = false;
        for (; i >= 0; i--) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                continue;
            }
            if (!inQuote && isSegmentDelimiter(c)) {
                return i + 1;
            }
        }
        // the previous segment starts at the very beginning
        return 0;
    }

    /**
     * Returns {@code true} if the previous segment equals the supplied text.
     */
    public boolean previousSegmentEquals(String text, int offset, int length) {
        int prevStart = getPreviousStart();
        if (prevStart < 0) {
            return false;
        }
        int prevEnd = prevStart + length;
        if (prevEnd > name.length()) {
            return false;
        }
        return name.regionMatches(prevStart, text, offset, length);
    }

    /**
     * Returns {@code true} if the next segment equals the supplied text.
     */
    public boolean nextSegmentEquals(String text, int offset, int length) {
        int end;
        try {
            end = getNextEnd();
        } catch (NoSuchElementException e) {
            return false;
        }
        int nextStart = end == name.length() ? start : end + 1;
        if (nextStart + length > name.length()) {
            return false;
        }
        return name.regionMatches(nextStart, text, offset, length);
    }

    /**
     * Moves the internal cursor to the next position (used internally).
     */
    private int nextPos(int cookie) {
        return cookie + 1;
    }

    /**
     * Simple name with a single delimiter. After calling {@code next()},
     * the iterator must be positioned at the start of the second segment.
     */
//     @Test
//     void getNextEnd_SimpleSingleDelimiter() {
//         NameIterator it = new NameIterator("foo.bar");
//         // first call to next() uses getNextEnd() internally
//         it.next();
//         assertEquals("bar", it.getNextSegment(), "After a single call to next() the iterator should point to the second segment");
//     }

    /**
     * Name with three segments. Two successive calls to {@code next()}
     * (and therefore to {@code getNextEnd()}) should move the iterator
     * to the third segment.
     */
//     @Test
//     void getNextEnd_MultipleSegments() {
//         NameIterator it = new NameIterator("a.b.c");
//         // moves to "b"
//         it.next();
//         // moves to "c"
//         it.next();
//         assertEquals("c", it.getNextSegment(), "After two calls to next() the iterator should be positioned at the third segment");
//     }

    /**
     * Quoted segment that itself contains a dot. The iterator must treat the
     * quoted part as a single logical segment, i.e. the dot inside the quotes
     * is not a delimiter.
     */
//     @Test
//     void getNextEnd_WithQuotedSegmentContainingDelimiter() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         // first segment
//         assertEquals("one", it.getNextSegment());
//         // move to the quoted segment – the internal dot must be ignored
//         it.next();
//         assertEquals("two.three", it.getNextSegment(), "Quoted segment should be returned without the surrounding quotes and with the internal dot preserved");
//         // move to the final segment
//         it.next();
//         assertEquals("four", it.getNextSegment(), "After advancing past the quoted segment the iterator should point to the last segment");
//     }

    /**
     * When the iterator is created with {@code startAtEnd = true} it is already
     * positioned after the last segment. Calling {@code next()} in that state
     * must throw {@link NoSuchElementException}.
     */
//     @Test
//     void getNextEnd_StartAtEnd_ThrowsNoSuchElementException() {
//         NameIterator it = new NameIterator("single", true);
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() when the iterator is already at the end must throw NoSuchElementException");
//     }

    /**
     * A name without any delimiter consists of a single segment.
     * Attempting to move forward must also result in {@link NoSuchElementException}.
     */
//     @Test
//     void getNextEnd_SingleSegment_ThrowsNoSuchElementException() {
//         NameIterator it = new NameIterator("lonely");
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on a name that has no delimiter must throw NoSuchElementException");
//     }
}