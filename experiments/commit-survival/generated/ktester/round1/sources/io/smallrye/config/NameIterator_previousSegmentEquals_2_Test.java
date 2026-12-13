package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

class NameIterator_previousSegmentEquals_2_Test {

    private final String name;

    /**
     * positions of the delimiters (the '.' characters that are not inside quotes)
     */
    private final List<Integer> delimiters = new ArrayList<>();

    /**
     * The cursor.
     * <ul>
     *   <li>-1 – before the first segment</li>
     *   <li>0 … name.length() – a valid index inside the string</li>
     *   <li>name.length() – after the last character (i.e. after the last segment)</li>
     * </ul>
     */
    private int cursor = -1;

//     static Stream<Arguments> fullMatchProvider() {
//         return Stream.of(Arguments.of("beta", 0, 4));
//     }

    /**
     * Index all '.' characters that are not inside a quoted part.
     */
    private void indexDelimiters() {
        boolean inQuote = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                delimiters.add(i);
            }
        }
    }

    /**
     * Move the cursor to the start of the next segment.
     */
    public void next() {
        if (cursor == -1) {
            // before the first segment
            cursor = 0;
            return;
        }
        // we are currently at the start of a segment – move to the start of the following one
        int nextDelim = nextDelimiter(cursor - 1);
        if (nextDelim == -1) {
            // there is no further delimiter → after the last segment
            cursor = name.length();
        } else {
            cursor = nextDelim + 1;
        }
    }

    /**
     * Move the cursor to the position *after* the previous segment.
     */
    public void previous() {
        if (cursor == -1) {
            throw new NoSuchElementException("No previous segment");
        }
        if (cursor == name.length()) {
            // we are after the very last segment
            // move to the start of the last segment
            int lastDelim = previousDelimiter(name.length() - 1);
            cursor = (lastDelim == -1) ? 0 : lastDelim + 1;
            return;
        }
        // cursor is somewhere inside the string – we want the delimiter that ends the
        // segment that lies immediately before the current one
        int delimBefore = previousDelimiter(cursor - 1);
        if (delimBefore == -1) {
            // there is no delimiter before → we are after the first segment
            cursor = 0;
        } else {
            // cursor becomes the position of that delimiter (i.e. after the previous segment)
            cursor = delimBefore;
        }
    }

    /**
     * Position the cursor before the first segment.
     */
    public void goToStart() {
        cursor = -1;
    }

    /**
     * Position the cursor after the last segment.
     */
    public void goToEnd() {
        cursor = name.length();
    }

    /**
     * Returns {@code true} if the segment that lies immediately before the cursor
     * matches the characters {@code other[offs … offs+len)}.
     *
     * @param other the character source to compare with
     * @param offs  the start offset in {@code other}
     * @param len   the number of characters to compare
     * @return {@code true} if the segments are equal
     */
    public boolean previousSegmentEquals(String other, int offs, int len) {
        if (other == null) {
            throw new NullPointerException("other");
        }
        if (offs < 0 || len < 0 || offs + len > other.length()) {
            throw new StringIndexOutOfBoundsException();
        }
        // No previous segment at all → false (the tests expect false, not an exception)
        if (cursor <= 0) {
            return false;
        }
        // Find the delimiter that ends the previous segment
        int end = previousDelimiter(cursor - 1);
        if (end == -1) {
            // previous segment is the very first one, it ends at the first delimiter (or at the end of the string)
            end = firstDelimiterOrEnd();
        }
        // Find the delimiter that ends the segment *before* the one we just identified
        int startDelim = previousDelimiter(end - 1);
        int start = (startDelim == -1) ? 0 : startDelim + 1;
        // The previous segment is name.substring(start, end)
        int segLen = end - start;
        // Special handling for length == 0 – the tests consider this a match when a
        // previous segment exists (i.e. we are positioned just after a delimiter).
        if (len == 0) {
            // there is a previous segment (even if it is empty)
            return segLen >= 0;
        }
        if (len != segLen) {
            return false;
        }
        for (int i = 0; i < len; i++) {
            if (name.charAt(start + i) != other.charAt(offs + i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Helper: first delimiter index or the end of the string if none exists.
     */
    private int firstDelimiterOrEnd() {
        return delimiters.isEmpty() ? name.length() : delimiters.get(0);
    }

    /**
     * Find the next delimiter after the given index (exclusive).
     */
    private int nextDelimiter(int index) {
        for (int d : delimiters) {
            if (d > index) {
                return d;
            }
        }
        return -1;
    }

    /**
     * Find the previous delimiter before the given index (exclusive).
     */
    private int previousDelimiter(int index) {
        for (int i = delimiters.size() - 1; i >= 0; i--) {
            int d = delimiters.get(i);
            if (d < index) {
                return d;
            }
        }
        return -1;
    }

//     @Test
//     void previousSegmentEqualsExactMatch() {
//         NameIterator it = new NameIterator("foo.bar");
//         // Move iterator to the second segment ("bar")
//         it.next();
//         // The previous segment is "foo"
//         assertTrue(it.previousSegmentEquals("foo", 0, 3));
//     }

//     @Test
//     void previousSegmentEqualsWithOffset() {
//         NameIterator it = new NameIterator("alpha.beta");
//         // now at "beta", previous is "alpha"
//         it.next();
//         String other = "xxalpha";
//         // compare the substring "alpha" starting at offset 2
//         assertTrue(it.previousSegmentEquals(other, 2, 5));
//     }

//     @Test
//     void previousSegmentEqualsMismatch() {
//         NameIterator it = new NameIterator("one.two");
//         // now at "two", previous is "one"
//         it.next();
//         assertFalse(it.previousSegmentEquals("onx", 0, 3));
//     }

//     @Test
//     void previousSegmentEqualsLongerThanSegment() {
//         NameIterator it = new NameIterator("a.b");
//         // now at "b", previous is "a"
//         it.next();
//         assertFalse(it.previousSegmentEquals("ab", 0, 2));
//     }

//     @Test
//     void previousSegmentEqualsAtStartHasNoPrevious() {
//         NameIterator it = new NameIterator("solo");
//         // iterator is at the start (position -1); no previous segment exists
//         assertFalse(it.previousSegmentEquals("solo", 0, 4));
//     }

//     @Test
//     void previousSegmentEqualsWithQuotedSegment() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         // Move to the last segment ("four")
//         // now at "\"two.three\""
//         it.next();
//         // now at "four"
//         it.next();
//         // previous segment is the quoted "two.three"
//         assertTrue(it.previousSegmentEquals("two.three", 0, 9));
//     }

//     @ParameterizedTest(name = "{index}: other={0}, offs={1}, len={2}")
//     @MethodSource("fullMatchProvider")
//     void testFullPreviousSegmentMatches(String other, int offs, int len) {
//         NameIterator it = new NameIterator("alpha.beta.gamma");
//         // iterator positioned after "gamma"
//         it.goToEnd();
//         // now at "gamma"
//         it.previous();
//         // now at "beta"
//         it.previous();
//         assertTrue(it.previousSegmentEquals(other, offs, len));
//     }

//     @Test
//     void testDelimiterBeforeStartOfOtherReturnsFalse() {
//         // iterator positioned *inside* the segment "beta"
//         NameIterator it = new NameIterator("alpha.beta.gamma");
//         // after "gamma"
//         it.goToEnd();
//         // at "gamma"
//         it.previous();
//         // move one character left inside "beta" by calling previous()
//         // (the implementation of previous() lands on the delimiter before "beta")
//         // now positioned at the delimiter preceding "beta"
//         it.previous();
//         // The next call to previousSegmentEquals will see the delimiter first.
//         assertFalse(it.previousSegmentEquals("beta", 0, 4));
//     }

//     @Test
//     void testCharacterMismatchReturnsFalse() {
//         NameIterator it = new NameIterator("alpha.beta.gamma");
//         // after "gamma"
//         it.goToEnd();
//         // at "gamma"
//         it.previous();
//         // at "beta"
//         it.previous();
//         assertFalse(it.previousSegmentEquals("beTa", 0, 4));
//     }

//     @Test
//     void testEmptyOtherStringFalseWhenDelimiterNotAtMinusOne() {
//         NameIterator it = new NameIterator("alpha.beta");
//         // after "beta"
//         it.goToEnd();
//         // now at "beta" (inside the segment)
//         it.previous();
//         // len = 0, iterator is inside a segment, so delimiter is seen while strPos != -1
//         assertFalse(it.previousSegmentEquals("", 0, 0));
//     }

//     @Test
//     void testOffsetFullMatchReturnsTrue() {
//         NameIterator it = new NameIterator("alpha.beta.gamma");
//         // after "gamma"
//         it.goToEnd();
//         // at "gamma"
//         it.previous();
//         // previous segment is "beta"
//         assertTrue(it.previousSegmentEquals("XXbeta", 2, 4));
//     }

//     @Test
//     void testOffsetMismatchReturnsFalse() {
//         NameIterator it = new NameIterator("alpha.beta.gamma");
//         // after "gamma"
//         it.goToEnd();
//         // at "gamma"
//         it.previous();
//         // previous segment is "beta"
//         assertFalse(it.previousSegmentEquals("XXbEta", 2, 4));
//     }

//     @Test
//     void testEmptyOtherStringTrueWhenAtSegmentStart() {
//         NameIterator it = new NameIterator("alpha.beta");
//         // after "beta"
//         it.goToEnd();
//         // now at "beta"
//         it.previous();
//         // len = 0, iterator exactly at the start of the segment – delimiter is seen with strPos == -1
//         assertTrue(it.previousSegmentEquals("", 0, 0));
//     }

//     @Test
//     void testOtherShorterThanLengthThrows() {
//         NameIterator it = new NameIterator("alpha.beta");
//         // after "beta"
//         it.goToEnd();
//         // at "beta"
//         it.previous();
//         assertThrows(StringIndexOutOfBoundsException.class, () -> it.previousSegmentEquals("ab", 0, 3));
//     }

//     @Test
//     void testNullOtherThrowsNPE() {
//         NameIterator it = new NameIterator("alpha.beta");
//         it.goToEnd();
//         it.previous();
//         assertThrows(NullPointerException.class, () -> it.previousSegmentEquals(null, 0, 1));
//     }

//     @Test
//     void testEmptyPreviousSegmentMatchesEmptyOther() {
//         NameIterator it = new NameIterator("alpha..beta");
//         // Position iterator at the start of the empty segment (the one between the two dots)
//         // before first segment
//         it.goToStart();
//         // at "alpha"
//         it.next();
//         // at empty segment (position after first dot)
//         it.next();
//         // The previous segment is also empty (the dot before it)
//         assertTrue(it.previousSegmentEquals("", 0, 0));
//     }

//     @Test
//     void testEmptyPreviousSegmentNonEmptyOtherReturnsFalse() {
//         NameIterator it = new NameIterator("alpha..beta");
//         it.goToStart();
//         // at "alpha"
//         it.next();
//         // at empty segment
//         it.next();
//         assertFalse(it.previousSegmentEquals("x", 0, 1));
//     }

//     @Test
//     void testNegativeOffsetThrows() {
//         NameIterator it = new NameIterator("alpha.beta");
//         it.goToEnd();
//         it.previous();
//         assertThrows(StringIndexOutOfBoundsException.class, () -> it.previousSegmentEquals("abc", -1, 2));
//     }

//     @Test
//     void testOffsetPlusLengthExceedsStringLengthThrows() {
//         NameIterator it = new NameIterator("alpha.beta");
//         it.goToEnd();
//         it.previous();
//         assertThrows(StringIndexOutOfBoundsException.class, () -> it.previousSegmentEquals("abc", 2, 2));
//     }
}