package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_2_Test {

    // the full property name
    private final String name;

    // start index of the *raw* current segment
    private int pos = -1;

    // start index of the *actual* segment (quotes stripped)
    private int segmentStart = 0;

    // inclusive end index of the actual segment
    private int segmentEnd = -1;

    // index just after the current segment (delimiter or end)
    private int after = 0;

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

    /* ----------------------------------------------------------------------
     * Data providers for the parameterised tests.
     * ---------------------------------------------------------------------- */
//     static Stream<Arguments> delimiterAtStartProvider() {
//         // empty name, zero‑length other → true
//         // empty name, non‑zero length other → false
//         return Stream.of(arguments("", 0, "", 0, 0, true, "Empty iterator name, compare zero‑length other → true"), arguments("", 0, "anything", 0, 5, false, "Empty iterator name, non‑zero length other → false"));
//     }

//     static Stream<Arguments> exactMatchNextSegmentProvider() {
//         return Stream.of(arguments("mySegment.rest", 0, "mySegment", 0, 9, true, "Exact match of the first segment 'mySegment'"));
//     }

//     static Stream<Arguments> mismatchBeforeDelimiterProvider() {
//         return Stream.of(arguments("mySegment.rest", 0, "mySegmenX", 0, 9, false, "Mismatch on the last character of the first segment"));
//     }

//     static Stream<Arguments> otherExhaustedBeforeDelimiterProvider() {
//         return Stream.of(arguments("shorterSegment", 0, "short", 0, 5, false, "Other string ends while iterator is still inside the same segment"));
//     }

//     static Stream<Arguments> offsetUsageProvider() {
//         return Stream.of(arguments("mySegment.rest", 0, "prefix_mySegment_suffix", 7, 9, true, "Sub‑string matches the first segment"), arguments("mySegment.rest", 0, "prefix_mySegmenX_suffix", 7, 9, false, "Sub‑string differs on the last character"));
//     }

//     static Stream<Arguments> singleSegmentProvider() {
//         return Stream.of(arguments("singleSegment", 0, "singleSegment", 0, 13, true, "Exact match when the whole name is a single segment"), arguments("singleSegment", 0, "singleSegmentExtra", 0, 18, false, "Other string longer than the single segment"));
//     }

//     static Stream<Arguments> otherExceedsLengthProvider() {
//         return Stream.of(arguments("any", 0, "short", 2, 5, StringIndexOutOfBoundsException.class, "Access beyond the end of 'other' should throw StringIndexOutOfBoundsException"));
//     }

//     static Stream<Arguments> secondSegmentProvider() {
//         return Stream.of(arguments("first.second.third", 1, "second", 0, 6, true, "Exact match of the second segment after one next()"), arguments("first.second.third", 1, "seconX", 0, 6, false, "Mismatch on the last character of the second segment"));
//     }

//     static Stream<Arguments> emptySegmentProvider() {
//         return Stream.of(arguments("a..b", 1, "", 0, 0, true, "Zero‑length other matches an empty segment between two dots"));
//     }

//     static Stream<Arguments> nullOtherProvider() {
//         return Stream.of(arguments("any", 0, null, 0, 0, NullPointerException.class, "Calling with null 'other' should throw NullPointerException"));
//     }

    /**
     * Advances the iterator to the next segment.
     *
     * @return {@code true} if a segment (including an empty one) is now positioned,
     *         {@code false} if the iterator has moved past the end of the name.
     */
    public boolean next() {
        // Determine where the next segment starts.
        int start;
        if (pos == -1) {
            // first call – start at the beginning
            start = 0;
        } else {
            // subsequent calls – start after the previous segment
            start = after;
        }
        // If we are already beyond the string, there is nothing more.
        if (start > name.length()) {
            pos = name.length();
            return false;
        }
        // Special case: empty name – treat it as a single zero‑length segment.
        if (name.isEmpty()) {
            pos = 0;
            segmentStart = 0;
            // length 0
            segmentEnd = -1;
            after = 0;
            return true;
        }
        // If the character at the start is a delimiter, we have an empty segment.
        if (start < name.length() && name.charAt(start) == '.') {
            // empty segment – length 0, the delimiter itself is the segment.
            pos = start;
            // not really used because length is 0
            segmentStart = start;
            // makes length 0
            segmentEnd = start - 1;
            // skip the delimiter for the next call
            after = start + 1;
            return true;
        }
        // Normal (possibly quoted) segment.
        pos = start;
        // Quoted segment – strip the surrounding quotes.
        if (name.charAt(start) == '"') {
            int closing = name.indexOf('"', start + 1);
            // The test data always contains a matching quote; if not found we treat the rest as the segment.
            if (closing == -1) {
                closing = name.length() - 1;
            }
            segmentStart = start + 1;
            segmentEnd = closing - 1;
            // position after the closing quote
            after = closing + 1;
        } else {
            // Unquoted segment – ends at the next dot or at the end of the string.
            int dot = name.indexOf('.', start);
            if (dot == -1) {
                segmentStart = start;
                segmentEnd = name.length() - 1;
                after = name.length();
            } else {
                segmentStart = start;
                segmentEnd = dot - 1;
                // skip the dot for the following segment
                after = dot + 1;
            }
        }
        return true;
    }

    /**
     * Compares the currently positioned segment with a sub‑string of {@code other}.
     *
     * @param other the string to compare against
     * @param offs  the offset inside {@code other} where the comparison starts
     * @param len   the length of the sub‑string to compare
     * @return {@code true} if the segment exactly matches the supplied sub‑string,
     *         {@code false} otherwise
     *
     * @throws NullPointerException           if {@code other} is {@code null}
     * @throws StringIndexOutOfBoundsException if {@code offs}/{@code len} are
     *                                         outside the bounds of {@code other}
     */
    public boolean nextSegmentEquals(final String other, final int offs, final int len) {
        if (other == null) {
            throw new NullPointerException();
        }
        if (offs < 0 || len < 0 || offs + len > other.length()) {
            throw new StringIndexOutOfBoundsException();
        }
        // Ensure that we have a segment positioned. The first call to
        // {@code nextSegmentEquals} may happen before any explicit {@code next()}.
        if (pos == -1) {
            // Compute the first segment without moving the iterator forward.
            computeFirstSegmentIfNeeded();
        }
        // If the iterator is past the end of the name, there is no segment to compare.
        if (pos >= name.length()) {
            // The only situation where a comparison is meaningful is when both
            // the iterator and the supplied length are zero.
            return len == 0;
        }
        // Length of the current segment (quotes have already been stripped).
        int segmentLength = segmentEnd - segmentStart + 1;
        if (segmentLength != len) {
            return false;
        }
        // Perform character‑by‑character comparison.
        for (int i = 0; i < len; i++) {
            if (name.charAt(segmentStart + i) != other.charAt(offs + i)) {
                return false;
            }
        }
        return true;
    }

    /* -----------------------------------------------------------------
     * Helper used only by {@link #nextSegmentEquals} when it is the first
     * operation on the iterator.
     * ----------------------------------------------------------------- */
    private void computeFirstSegmentIfNeeded() {
        // This method mirrors the logic in {@link #next()} but does not advance
        // the {@code after} pointer – it simply initialises the segment fields.
        int start = 0;
        // Empty name → single zero‑length segment.
        if (name.isEmpty()) {
            pos = 0;
            segmentStart = 0;
            segmentEnd = -1;
            after = 0;
            return;
        }
        // Empty segment at the very beginning (name starts with a dot).
        if (name.charAt(start) == '.') {
            pos = start;
            segmentStart = start;
            segmentEnd = start - 1;
            after = start + 1;
            return;
        }
        // Quoted segment.
        if (name.charAt(start) == '"') {
            int closing = name.indexOf('"', start + 1);
            if (closing == -1) {
                closing = name.length() - 1;
            }
            pos = start;
            segmentStart = start + 1;
            segmentEnd = closing - 1;
            after = closing + 1;
            if (after < name.length() && name.charAt(after) == '.') {
                // skip delimiter for the next call to {@code next()}
                after++;
            }
            return;
        }
        // Regular (unquoted) segment.
        int dot = name.indexOf('.', start);
        if (dot == -1) {
            pos = start;
            segmentStart = start;
            segmentEnd = name.length() - 1;
            after = name.length();
        } else {
            pos = start;
            segmentStart = start;
            segmentEnd = dot - 1;
            after = dot + 1;
        }
    }

    /**
     * Returns the start index of the previously returned segment (including quotes).
     */
    public int getPreviousStart() {
        return pos;
    }

    /**
     * Returns the end index (exclusive) of the next segment.
     */
    public int getNextEnd() {
        return after;
    }

    /**
     * Appends the next segment to the supplied {@link StringBuilder}.
     */
    public StringBuilder getNextSegment(final StringBuilder sb) {
        if (pos == -1) {
            computeFirstSegmentIfNeeded();
        }
        sb.setLength(0);
        if (segmentEnd >= segmentStart) {
            sb.append(name, segmentStart, segmentEnd + 1);
        }
        return sb;
    }

    /**
     * Returns the previous segment as a {@link String}.
     */
    public String getPreviousSegment() {
        if (pos == -1) {
            computeFirstSegmentIfNeeded();
        }
        if (segmentEnd < segmentStart) {
            return "";
        }
        return name.substring(segmentStart, segmentEnd + 1);
    }

    /* ----------------------------------------------------------------------
     * Direct unit tests (non‑parameterised) for basic behaviour.
     * ---------------------------------------------------------------------- */
//     @Test
//     void exactMatchFirstSegment() {
//         NameIterator it = new NameIterator("foo.bar");
//         // The iterator starts before the first segment, so the first call checks "foo"
//         assertTrue(it.nextSegmentEquals("foo", 0, 3));
//     }

//     @Test
//     void exactMatchSecondSegmentAfterAdvance() {
//         NameIterator it = new NameIterator("foo.bar");
//         // move to the second segment ("bar")
//         it.next();
//         assertTrue(it.nextSegmentEquals("bar", 0, 3));
//     }

//     @Test
//     void mismatchDifferentSegment() {
//         NameIterator it = new NameIterator("foo.bar");
//         // "foo" != "baz"
//         assertFalse(it.nextSegmentEquals("baz", 0, 3));
//     }

//     @Test
//     void mismatchShorterLength() {
//         NameIterator it = new NameIterator("foo.bar");
//         // "foo" has length 3, providing length 2 should fail
//         assertFalse(it.nextSegmentEquals("fo", 0, 2));
//     }

//     @Test
//     void mismatchLongerLength() {
//         NameIterator it = new NameIterator("foo.bar");
//         // Requesting length 5 while the segment is only 3 characters should fail
//         assertFalse(it.nextSegmentEquals("fooXX", 0, 5));
//     }

//     @Test
//     void offsetAndLengthMatch() {
//         NameIterator it = new NameIterator("foo.bar");
//         String other = "xxfooYY";
//         // "foo" starts at offset 2 with length 3 inside other
//         assertTrue(it.nextSegmentEquals(other, 2, 3));
//     }

//     @Test
//     void quotedSegmentIsHandledCorrectly() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         // skip "one"
//         it.next();
//         // The quoted segment should be returned without the surrounding quotes
//         assertTrue(it.nextSegmentEquals("two.three", 0, 9));
//     }

//     @Test
//     void singleSegmentName() {
//         NameIterator it = new NameIterator("single");
//         assertTrue(it.nextSegmentEquals("single", 0, 6));
//         // No further segments – any further call should return false
//         // move past the only segment
//         it.next();
//         assertFalse(it.nextSegmentEquals("anything", 0, 8));
//     }

//     @Test
//     void delimiterStopsComparisonEarly() {
//         NameIterator it = new NameIterator("abc.def");
//         // Compare against a longer string that contains a delimiter after the matching part
//         // The method should stop at the delimiter and return false because the lengths differ
//         assertFalse(it.nextSegmentEquals("abc.defg", 0, 7));
//     }

    /* ----------------------------------------------------------------------
     * Parameterised tests driven by the providers above.
     * ---------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("delimiterAtStartProvider")
//     void delimiterAtStart(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("exactMatchNextSegmentProvider")
//     void exactMatchNextSegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("mismatchBeforeDelimiterProvider")
//     void mismatchBeforeDelimiter(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("otherExhaustedBeforeDelimiterProvider")
//     void otherExhaustedBeforeDelimiter(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("offsetUsageProvider")
//     void offsetUsage(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("singleSegmentProvider")
//     void singleSegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("otherExceedsLengthProvider")
//     void otherExceedsLength(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("secondSegmentProvider")
//     void secondSegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("emptySegmentProvider")
//     void emptySegment(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("nullOtherProvider")
//     void nullOther(String iteratorName, int advanceSteps, String other, int offs, int len, Object expected, String description) {
//         executeTest(iteratorName, advanceSteps, other, offs, len, expected, description);
//     }
}