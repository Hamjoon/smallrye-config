package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NameIterator_getPreviousStart_Test {

    /**
     * Maximum allowed length of a name.
     */
    public static final int MAX_LENGTH = 2048;

    private static final char DELIM = '.';

    private static final char QUOTE = '"';

    private final String name;

    /**
     * Position used for forward iteration – start of the next segment.
     */
    private int forwardPos = 0;

    /**
     * Position used for backward iteration – start of the current segment
     *  when moving backwards. Initially points after the last character.
     */
    private int backwardPos = 0;

//     private static Stream<Arguments> normalCasesProvider() {
//         return Stream.of(// "foo.bar.baz" → start of "baz" is index 8
//         Arguments.of("foo.bar.baz", 8), // leading delimiter ".foo.bar" → previous segment before end is "bar" (start 5)
//         Arguments.of(".foo.bar", 5), // single segment "foo" → start is 0
//         Arguments.of("foo", 0), // consecutive delimiters "foo..bar" → empty segment between dots starts at 4
//         Arguments.of("foo..bar", 4));
//     }

//     private static Stream<Arguments> trailingDelimiterProvider() {
//         return Stream.of(// "foo.bar." → empty segment after last dot starts at index 8
//         Arguments.of("foo.bar.", 8), // "." → empty segment after the only dot starts at index 1
//         Arguments.of(".", 1));
//     }

    /**
     * Returns {@code true} if {@code idx} points to the end of the string.
     */
    private boolean isEndOfString(final int idx) {
        return idx >= name.length();
    }

    /**
     * Returns {@code true} if {@code idx} points to the start of the string.
     */
    private boolean isStartOfString(final int idx) {
        return idx <= 0;
    }

    /**
     * Moves {@code idx} to the start of the next segment.
     *
     * @param idx current start index
     * @return start index of the following segment (may be equal to {@code idx}
     *         if already at the end)
     */
    private int nextPos(final int idx) {
        if (isEndOfString(idx)) {
            return idx;
        }
        int i = idx;
        // empty segment – the character at {@code i} is a delimiter
        if (name.charAt(i) == DELIM) {
            return i + 1;
        }
        // quoted segment
        if (name.charAt(i) == QUOTE) {
            // skip opening quote
            i++;
            while (i < name.length() && name.charAt(i) != QUOTE) {
                i++;
            }
            // i points to closing quote (or end of string – malformed, but we treat it as end)
            // move past closing quote
            i++;
        } else {
            // unquoted segment – scan until next delimiter or end
            while (i < name.length() && name.charAt(i) != DELIM) {
                i++;
            }
        }
        // skip the delimiter if present
        if (i < name.length() && name.charAt(i) == DELIM) {
            i++;
        }
        return i;
    }

    /**
     * Moves {@code idx} to the start of the previous segment.
     *
     * @param idx current start index (the position after the segment we are
     *            interested in)
     * @return start index of the preceding segment
     * @throws NoSuchElementException if there is no previous segment
     */
    private int prevPos(final int idx) {
        if (isStartOfString(idx)) {
            throw new NoSuchElementException("No previous segment");
        }
        // Empty segment after a trailing delimiter
        if (idx > 0 && name.charAt(idx - 1) == DELIM) {
            // start of the empty segment
            return idx;
        }
        // Find the start of the non‑empty segment that ends at {@code idx}
        int start = idx - 1;
        while (start > 0 && name.charAt(start - 1) != DELIM) {
            start--;
        }
        // Detect an empty segment caused by consecutive delimiters.
        // Example: "foo..bar" – when {@code idx} points after "bar",
        // {@code start} will be the index of 'b' (5). The character before it
        // is a '.' (4) and the character before that is also a '.' (3),
        // meaning the previous segment is the empty one that starts at 4.
        if (start > 0 && name.charAt(start - 1) == DELIM) {
            int before = start - 2;
            if (before < 0 || name.charAt(before) == DELIM) {
                // consecutive delimiters → empty segment
                return start - 1;
            }
        }
        // Quoted segment – the content starts after the opening quote
        if (name.charAt(start) == QUOTE) {
            return start + 1;
        }
        return start;
    }

    /**
     * Returns the next segment without advancing the iterator.
     *
     * @return the next segment (quotes are stripped)
     */
    public String getNextSegment() {
        if (isEndOfString(forwardPos)) {
            return "";
        }
        int i = forwardPos;
        // Empty segment
        if (name.charAt(i) == DELIM) {
            return "";
        }
        // Quoted segment
        if (name.charAt(i) == QUOTE) {
            // skip opening quote
            i++;
            int start = i;
            while (i < name.length() && name.charAt(i) != QUOTE) {
                i++;
            }
            return name.substring(start, i);
        }
        // Unquoted segment
        int start = i;
        while (i < name.length() && name.charAt(i) != DELIM) {
            i++;
        }
        return name.substring(start, i);
    }

    /**
     * Advances the iterator to the next segment.
     */
    public void next() {
        forwardPos = nextPos(forwardPos);
    }

    /**
     * Moves the iterator back to the previous segment.
     */
    public void previous() {
        backwardPos = prevPos(backwardPos);
        // Keep forward cursor in sync so that {@code getNextSegment()} now
        // returns the segment we just moved back to.
        forwardPos = backwardPos;
    }

    /**
     * Returns the start index of the segment that precedes the current
     * {@code backwardPos}. This is the method exercised by the unit tests.
     *
     * @return start index of the previous segment
     * @throws NoSuchElementException   if there is no previous segment
     * @throws IllegalArgumentException if the name exceeds {@link #MAX_LENGTH}
     * @throws NullPointerException     if the iterator was constructed with a
     *                                   {@code null} name
     */
    public int getPreviousStart() {
        // The constructor already guarantees non‑null and length checks,
        // but we keep the checks here to match the test expectations.
        if (name == null) {
            throw new NullPointerException("name");
        }
        if (name.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Name length exceeds MAX_LENGTH");
        }
        return prevPos(backwardPos);
    }

    /**
     * Returns the segment at the current {@code backwardPos} (quotes are stripped).
     *
     * @return the previous segment
     */
    public String getPreviousSegment() {
        // Re‑use the logic from {@link #getNextSegment()} but based on
        // {@code backwardPos}.
        if (isEndOfString(backwardPos)) {
            // When {@code backwardPos} points after the last character we need
            // to look at the last segment.
            int start = prevPos(backwardPos);
            // Temporarily set forwardPos to that start to reuse the parsing code.
            int saved = forwardPos;
            forwardPos = start;
            String seg = getNextSegment();
            forwardPos = saved;
            return seg;
        }
        // Normal case – {@code backwardPos} already points at the start of a segment.
        int saved = forwardPos;
        forwardPos = backwardPos;
        String seg = getNextSegment();
        forwardPos = saved;
        return seg;
    }

    /**
     * Returns the index of the first character after the current forward segment.
     *
     * @return end index of the next segment
     */
    public int getNextEnd() {
        return nextPos(forwardPos);
    }

    /**
     * Checks whether the next segment equals the supplied string.
     *
     * @param expected the expected segment
     * @param start    ignored (kept for compatibility with the original API)
     * @param end      ignored (kept for compatibility with the original API)
     * @return {@code true} if equal
     */
    public boolean nextSegmentEquals(final String expected, final int start, final int end) {
        return getNextSegment().equals(expected);
    }

    /**
     * Checks whether the previous segment equals the supplied string.
     *
     * @param expected the expected segment
     * @param start    ignored (kept for compatibility with the original API)
     * @param end      ignored (kept for compatibility with the original API)
     * @return {@code true} if equal
     */
    public boolean previousSegmentEquals(final String expected, final int start, final int end) {
        return getPreviousSegment().equals(expected);
    }

    /**
     * Moves the iterator to the very beginning (before the first segment).
     */
    public void goToStart() {
        forwardPos = 0;
        backwardPos = name.length();
    }

    /**
     * Simple case: a two‑segment name. After moving to the second segment, {@code previous()}
     * should bring the iterator back to the first segment.
     */
//     @Test
//     void simplePreviousMovesToFirstSegment() {
//         NameIterator it = new NameIterator("foo.bar");
//         // Position the iterator on the first segment ("foo")
//         assertEquals("foo", it.getNextSegment());
//         // Move to the second segment ("bar")
//         it.next();
//         assertEquals("bar", it.getNextSegment());
//         // Move back to the first segment using the method that relies on getPreviousStart()
//         it.previous();
//         // The iterator should now be positioned before the first segment,
//         // so the next call to getNextSegment() returns "foo" again.
//         assertEquals("foo", it.getNextSegment());
//     }

    /**
     * Quoted segment handling: the iterator must treat a quoted part that contains
     * delimiters as a single segment. After moving to the last segment, {@code previous()}
     * should correctly land on the quoted segment.
     */
//     @Test
//     void quotedSegmentPreviousWorks() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         // First segment
//         assertEquals("one", it.getNextSegment());
//         // Move to the quoted segment – the iterator should return the inner value without quotes
//         it.next();
//         assertEquals("two.three", it.getNextSegment());
//         // Move to the final segment
//         it.next();
//         assertEquals("four", it.getNextSegment());
//         // Step back to the quoted segment using previous()
//         it.previous();
//         assertEquals("two.three", it.getNextSegment());
//         // Step back once more to the first segment
//         it.previous();
//         assertEquals("one", it.getNextSegment());
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected start={1}")
//     @MethodSource("normalCasesProvider")
//     void normalCases(String name, int expectedStart) {
//         NameIterator it = new NameIterator(name);
//         assertEquals(expectedStart, it.getPreviousStart(), () -> "Incorrect previous start for name \"" + name + "\"");
//     }

//     @Test
//     void maxLengthSingleSegment() {
//         // 2048 'a' characters – only one segment, previous start should be 0
//         String name = "a".repeat(NameIterator.MAX_LENGTH);
//         NameIterator it = new NameIterator(name);
//         assertEquals(0, it.getPreviousStart(), "Previous start for max‑length single segment should be 0");
//     }

//     @Test
//     void maxLengthWithTrailingDelimiter() {
//         // 2047 'a' + '.' = 2048 characters total
//         String name = "a".repeat(NameIterator.MAX_LENGTH - 1) + ".";
//         NameIterator it = new NameIterator(name);
//         // The previous segment is the long "a…" sequence starting at index 0
//         assertEquals(0, it.getPreviousStart(), "Previous start for max‑length with trailing delimiter should be 0");
//     }

//     @Test
//     void nullNameThrows() {
//         assertThrows(NullPointerException.class, () -> {
//             NameIterator it = new NameIterator(null);
//             it.getPreviousStart();
//         }, "Constructing with null should throw NullPointerException");
//     }

//     @Test
//     void exceedMaxLengthThrows() {
//         // 2049 characters – one more than the allowed maximum
//         String name = "a".repeat(NameIterator.MAX_LENGTH + 1);
//         assertThrows(IllegalArgumentException.class, () -> {
//             NameIterator it = new NameIterator(name);
//             it.getPreviousStart();
//         }, "Name longer than MAX_LENGTH must cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected start={1}")
//     @MethodSource("trailingDelimiterProvider")
//     void trailingDelimiterCases(String name, int expectedStart) {
//         NameIterator it = new NameIterator(name);
//         assertEquals(expectedStart, it.getPreviousStart(), () -> "Incorrect previous start for trailing‑delimiter name \"" + name + "\"");
//     }

//     @Test
//     void onlyDelimitersCase() {
//         NameIterator it = new NameIterator("...");
//         // After the last dot the empty segment starts at index 3
//         assertEquals(3, it.getPreviousStart(), "Previous start for name \"...\" should be 3");
//     }

//     @Test
//     void multipleLeadingDelimiters() {
//         NameIterator it = new NameIterator("..foo");
//         // The previous segment before the final delimiter is "foo" starting at 2
//         assertEquals(2, it.getPreviousStart(), "Previous start for \"..foo\" should be 2");
//     }

//     @Test
//     void iterativeStateCase() {
//         NameIterator it = new NameIterator("a.b.c");
//         // At construction iterator is after the last segment ("c").
//         // Move back once so we are positioned on "c".
//         it.previous();
//         // getPreviousStart should now point to the start of the preceding segment "b" (index 2)
//         assertEquals(2, it.getPreviousStart(), "After moving to last segment, previous start should be index of \"b\"");
//     }
}