package io.smallrye.config;

import java.util.NoSuchElementException;

class NameIterator_getNextSegment_Test {

    /**
     * Maximum allowed length for a single segment.
     */
    public static final int MAX_LENGTH = 2048;

    private final String name;

    private final boolean nameEndsWithDelimiter;

    /**
     * Position of the next segment start.
     * <ul>
     *   <li>0 … {@code name.length()} – normal positions.</li>
     *   <li>{@code name.length()} – points to a possible trailing empty segment
     *        (only valid when the name ends with a delimiter and the empty segment
     *        has not yet been consumed).</li>
     *   <li>{@code name.length() + 1} – cursor is after the end of the name (no more
     *        segments, but {@code hasPrevious()} may still be {@code true}).</li>
     *   <li>-1 – cursor is before the start of the name.</li>
     * </ul>
     */
    private int pos;

    /**
     * Has the trailing empty segment (if any) already been returned?
     */
    private boolean trailingEmptyReturned;

    /**
     * Helper to build a string of a given length consisting of the supplied character.
     */
    private static String repeat(char c, int length) {
        char[] arr = new char[length];
        java.util.Arrays.fill(arr, c);
        return new String(arr);
    }

//     static Stream<Arguments> normalBehaviorProvider() {
//         return Stream.of(Arguments.of("alpha.beta.gamma", new String[] { "alpha", "beta", "gamma" }), Arguments.of("single", new String[] { "single" }), Arguments.of(".leadingDot", new String[] { "", "leadingDot" }), Arguments.of("trailingDot.", new String[] { "trailingDot", "" }), Arguments.of("a..c", new String[] { "a", "", "c" }));
//     }

//     static Stream<Arguments> emptySegmentsProvider() {
//         return Stream.of(// name ".." – three calls
//         Arguments.of("..", 0, ""), Arguments.of("..", 1, ""), Arguments.of("..", 2, "java.util.NoSuchElementException"), // name "..." – four calls
//         Arguments.of("...", 0, ""), Arguments.of("...", 1, ""), Arguments.of("...", 2, ""), Arguments.of("...", 3, "java.util.NoSuchElementException"));
//     }

    /**
     * Returns {@code true} if there is another segment that can be read.
     */
    public boolean hasNext() {
        if (pos < name.length()) {
            return true;
        }
        // a trailing empty segment exists only when the name ends with a delimiter
        // and we have not yet returned it
        return pos == name.length() && nameEndsWithDelimiter && !trailingEmptyReturned;
    }

    /**
     * Returns {@code true} if there is a previous segment that can be read.
     */
    public boolean hasPrevious() {
        // any position greater than 0 (including the special "after end" position)
        // means there is at least one segment before the cursor
        return pos > 0;
    }

    /**
     * Returns the next segment without moving the cursor.
     */
    public String getNextSegment() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        // trailing empty segment (name ends with '.')
        if (pos == name.length()) {
            return "";
        }
        // empty segment caused by a delimiter at the current position
        if (name.charAt(pos) == '.') {
            return "";
        }
        // normal segment – scan until the next delimiter that is not inside quotes
        int i = pos;
        boolean inQuote = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                break;
            }
            i++;
        }
        String segment = name.substring(pos, i);
        segment = stripQuotes(segment);
        validateSegmentLength(segment);
        return segment;
    }

    /**
     * Returns the previous segment without moving the cursor.
     */
    public String getPreviousSegment() {
        if (!hasPrevious()) {
            throw new NoSuchElementException();
        }
        // Determine the logical end of the previous segment
        int end = pos;
        // If we are positioned on the trailing empty segment, the previous segment ends
        // before the final delimiter.
        if (pos == name.length() && nameEndsWithDelimiter && !trailingEmptyReturned) {
            // ignore the trailing dot
            end = name.length() - 1;
        }
        // Scan backwards to find the preceding delimiter that is not inside quotes
        int i = end - 1;
        boolean inQuote = false;
        while (i >= 0) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                // delimiter found – segment starts after it
                String segment = name.substring(i + 1, end);
                segment = stripQuotes(segment);
                return segment;
            }
            i--;
        }
        // No delimiter found – the segment starts at the beginning of the name
        String segment = name.substring(0, end);
        segment = stripQuotes(segment);
        return segment;
    }

    /**
     * Moves the cursor forward to the next segment.
     */
    public void next() {
        if (!hasNext()) {
            // move to a position that is clearly after the end
            pos = name.length() + 1;
            return;
        }
        // Consuming the trailing empty segment
        if (pos == name.length()) {
            trailingEmptyReturned = true;
            pos = name.length() + 1;
            return;
        }
        // Empty segment caused by a delimiter at the current position
        if (name.charAt(pos) == '.') {
            // skip the delimiter
            pos = pos + 1;
            return;
        }
        // Normal segment – find the next delimiter (outside quotes)
        int i = pos;
        boolean inQuote = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                break;
            }
            i++;
        }
        // i is either the delimiter or the end of the string
        if (i < name.length()) {
            // skip the delimiter
            pos = i + 1;
        } else {
            // reached the end of the name
            pos = name.length();
        }
    }

    /**
     * Moves the cursor forward {@code n} segments (or to the end).
     */
    public void next(int n) {
        if (n <= 0) {
            return;
        }
        // fast‑forward without looping when we are already past the end
        if (!hasNext()) {
            pos = name.length() + 1;
            return;
        }
        // simple loop – the number of segments is normally small
        for (int i = 0; i < n && hasNext(); i++) {
            next();
        }
        // if we exhausted the iterator before consuming all steps, ensure we are
        // positioned after the end
        if (!hasNext()) {
            pos = name.length() + 1;
        }
    }

    /**
     * Moves the cursor backwards to the previous segment.
     */
    public void previous() {
        // already before the first segment – stay there
        if (pos == -1) {
            return;
        }
        // If we are after the end (pos == name.length()+1) move to the logical
        // position that represents the last segment (or the trailing empty segment).
        if (pos == name.length() + 1) {
            if (nameEndsWithDelimiter && !trailingEmptyReturned) {
                // point to the trailing empty segment
                pos = name.length();
            } else {
                // point to the start of the last real segment
                int lastDelim = name.lastIndexOf('.');
                pos = (lastDelim == -1) ? 0 : lastDelim + 1;
            }
            return;
        }
        // If we are on the trailing empty segment, move to the segment before the
        // final delimiter.
        if (pos == name.length() && nameEndsWithDelimiter && !trailingEmptyReturned) {
            // ignore the trailing delimiter and find the previous delimiter
            int lastDelim = name.lastIndexOf('.', name.length() - 2);
            pos = (lastDelim == -1) ? 0 : lastDelim + 1;
            // the empty segment is now considered consumed
            trailingEmptyReturned = true;
            return;
        }
        // Normal case – we are at the start of a segment (or at an empty segment
        // caused by a leading delimiter). Move to the start of the previous segment.
        if (pos == 0) {
            // moving before the start
            pos = -1;
            return;
        }
        // Scan backwards to find the delimiter that precedes the current segment.
        // character just before the delimiter that separates the previous segment
        int i = pos - 2;
        boolean inQuote = false;
        while (i >= 0) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                // delimiter found – the previous segment starts after it
                pos = i + 1;
                return;
            }
            i--;
        }
        // No delimiter found – the previous segment starts at the very beginning
        pos = 0;
    }

    /**
     * Resets the iterator to the start of the name.
     */
    public void goToStart() {
        pos = 0;
        trailingEmptyReturned = false;
    }

    /**
     * Positions the iterator after the last delimiter (i.e. at the end).
     */
    public void goToEnd() {
        pos = name.length();
        trailingEmptyReturned = false;
    }

    private static String stripQuotes(String s) {
        if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static void validateSegmentLength(String s) {
        if (s.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("segment too long");
        }
    }

//     @Test
//     void singleSegment() {
//         NameIterator iterator = new NameIterator("foo");
//         assertEquals("foo", iterator.getNextSegment(), "The only segment should be returned");
//         // The iterator does not move forward on getNextSegment, so a second call returns the same value
//         assertEquals("foo", iterator.getNextSegment(), "Repeated call must return the same segment");
//     }

//     @Test
//     void multipleSegmentsSequentialAccess() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         // first segment
//         assertEquals("a", iterator.getNextSegment());
//         // move forward
//         iterator.next();
//         assertEquals("b", iterator.getNextSegment());
//         iterator.next();
//         assertEquals("c", iterator.getNextSegment());
//         // after the last segment there is no next segment
//         iterator.next();
//         assertFalse(iterator.hasNext(), "Iterator should report no further segments");
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment when no segment is available must throw");
//     }

//     @Test
//     void quotedSegmentIsUnquoted() {
//         // The iterator should treat quoted parts as a single segment without the surrounding quotes.
//         NameIterator iterator = new NameIterator("one.\"two.three\".four");
//         assertEquals("one", iterator.getNextSegment());
//         // advance to the quoted segment
//         iterator.next();
//         assertEquals("two.three", iterator.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
//         // advance to the last segment
//         iterator.next();
//         assertEquals("four", iterator.getNextSegment());
//     }

//     @Test
//     void emptyNameHasNoSegments() {
//         NameIterator iterator = new NameIterator("");
//         assertFalse(iterator.hasNext(), "Empty name must have no segments");
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment on an empty iterator must throw");
//     }

//     @Test
//     void nameLongerThanMaximumThrows() {
//         // Build a name that exceeds the allowed maximum length (2048)
//         StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
//         for (int i = 0; i <= NameIterator.MAX_LENGTH; i++) {
//             sb.append('a');
//         }
//         String tooLong = sb.toString();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Creating a NameIterator with a name longer than MAX_LENGTH must fail");
//         assertTrue(ex.getMessage().contains("too long"));
//     }

//     @Test
//     void startAtEndConstructorPositionedAtDelimiter() {
//         // When startAtEnd = true the iterator is positioned after the last delimiter (i.e., at the end)
//         NameIterator iterator = new NameIterator("foo.bar", true);
//         // At the end there is no next segment, but there is a previous one
//         assertFalse(iterator.hasNext(), "When started at end, hasNext must be false");
//         assertTrue(iterator.hasPrevious(), "When started at end, hasPrevious must be true");
//         // getPreviousSegment should give the last segment without moving the cursor
//         assertEquals("bar", iterator.getPreviousSegment());
//         // Calling getNextSegment now should throw because we are already at the end
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "getNextSegment at the end of the name must throw");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' → expected segment ''{1}''")
//     @MethodSource("normalBehaviorProvider")
//     void normalBehaviorSequentialRetrieval(String name, String[] expectedSegments) {
//         NameIterator iterator = new NameIterator(name);
//         for (String expected : expectedSegments) {
//             assertEquals(expected, iterator.getNextSegment(), () -> "Expected segment '" + expected + "' for name '" + name + "'");
//             iterator.next();
//         }
//         // after consuming all expected segments, hasNext should be false
//         assertFalse(iterator.hasNext(), "Iterator should report no further segments");
//     }

//     @Test
//     void segmentExactlyMaxLengthIsAccepted() {
//         String maxSegment = repeat('X', NameIterator.MAX_LENGTH);
//         NameIterator iterator = new NameIterator(maxSegment);
//         assertEquals(maxSegment, iterator.getNextSegment(), "Segment with length exactly MAX_LENGTH must be returned unchanged");
//     }

//     @Test
//     void segmentExceedingMaxLengthThrows() {
//         String tooLong = repeat('Y', NameIterator.MAX_LENGTH + 1);
//         // The exception is thrown by the constructor according to the API contract
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Creating a NameIterator with a segment longer than MAX_LENGTH must fail");
//         assertTrue(ex.getMessage().contains("too long") || ex.getMessage().contains("MAX_LENGTH"));
//     }

//     @Test
//     void getNextSegmentAfterLastThrows() {
//         NameIterator iterator = new NameIterator("onlyOne");
//         assertEquals("onlyOne", iterator.getNextSegment());
//         // move past the only segment
//         iterator.next();
//         assertFalse(iterator.hasNext());
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment after the last segment must throw");
//     }

//     @Test
//     void getNextSegmentOnEmptyNameThrows() {
//         NameIterator iterator = new NameIterator("");
//         assertFalse(iterator.hasNext());
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment on an empty name must throw");
//     }

//     @Test
//     void hasNextAndNextConsistency() {
//         NameIterator iterator = new NameIterator("first.second");
//         // initially there is a next segment
//         assertTrue(iterator.hasNext(), "Before any call, hasNext() must be true");
//         // first segment
//         assertEquals("first", iterator.getNextSegment());
//         iterator.next();
//         // still another segment
//         assertTrue(iterator.hasNext(), "After first segment, hasNext() must still be true");
//         assertEquals("second", iterator.getNextSegment());
//         iterator.next();
//         // now we are past the last segment
//         assertFalse(iterator.hasNext(), "After consuming all segments, hasNext() must be false");
//     }

//     @Test
//     void goToStartResetsPosition() {
//         NameIterator iterator = new NameIterator("first.second.third");
//         assertEquals("first", iterator.getNextSegment());
//         // move to second
//         iterator.next();
//         // reset
//         iterator.goToStart();
//         assertEquals("first", iterator.getNextSegment(), "After goToStart(), getNextSegment() must return the first segment again");
//     }

//     @Test
//     void goToEndThenGetNextSegmentThrows() {
//         NameIterator iterator = new NameIterator("alpha.beta");
//         // consume all segments
//         while (iterator.hasNext()) {
//             iterator.next();
//         }
//         // explicitly position at the end
//         iterator.goToEnd();
//         assertFalse(iterator.hasNext(), "After goToEnd(), hasNext() must be false");
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment() when positioned at the end must throw");
//     }

//     @Test
//     void nextIntSkipsCorrectly() {
//         NameIterator iterator = new NameIterator("seg1.seg2.seg3.seg4");
//         // skip seg1 and seg2
//         iterator.next(2);
//         assertEquals("seg3", iterator.getNextSegment(), "After next(2), getNextSegment() must return the third segment");
//     }

//     @Test
//     void nextIntBeyondEndCausesExceptionOnSubsequentGet() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         // move past the end
//         iterator.next(5);
//         assertFalse(iterator.hasNext());
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "After next(int) beyond the end, getNextSegment() must throw");
//     }

//     @Test
//     void previousMovesBackOneSegment() {
//         NameIterator iterator = new NameIterator("one.two.three");
//         // consume first two segments
//         assertEquals("one", iterator.getNextSegment());
//         iterator.next();
//         assertEquals("two", iterator.getNextSegment());
//         iterator.next();
//         // step back to "two"
//         iterator.previous();
//         assertEquals("two", iterator.getNextSegment(), "After previous(), getNextSegment() must return the segment we stepped back to");
//     }

//     @Test
//     void previousOnFreshIteratorResultsInNoNextSegment() {
//         NameIterator iterator = new NameIterator("x.y");
//         // move before the start
//         iterator.previous();
//         assertFalse(iterator.hasNext(), "After previous() on a fresh iterator, hasNext() must be false");
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Calling getNextSegment() after moving before start must throw");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' – call {1}")
//     @MethodSource("emptySegmentsProvider")
//     void multipleEmptySegments(String name, int callIndex, String expected) {
//         NameIterator iterator = new NameIterator(name);
//         // advance to the required call index
//         for (int i = 0; i < callIndex; i++) {
//             // read segment
//             iterator.getNextSegment();
//             // move forward
//             iterator.next();
//         }
//         if (expected.startsWith("java.util.NoSuchElementException")) {
//             assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Expected NoSuchElementException on call " + callIndex + " for name '" + name + "'");
//         } else {
//             assertEquals(expected, iterator.getNextSegment(), "Expected segment on call " + callIndex + " for name '" + name + "'");
//         }
//     }

//     @Test
//     void whitespaceIsPreservedInSegments() {
//         NameIterator iterator = new NameIterator(" a . b ");
//         assertEquals(" a ", iterator.getNextSegment(), "Leading/trailing spaces are part of the first segment");
//         iterator.next();
//         assertEquals(" b ", iterator.getNextSegment(), "Spaces around the second token must be preserved");
//     }

//     @Test
//     void unicodeSegmentsAreReturnedUnchanged() {
//         NameIterator iterator = new NameIterator("αβ.γδ");
//         assertEquals("αβ", iterator.getNextSegment(), "First Unicode segment should be returned correctly");
//         iterator.next();
//         assertEquals("γδ", iterator.getNextSegment(), "Second Unicode segment should be returned correctly");
//     }

//     @Test
//     void trailingEmptySegmentIsReturnedThenThrows() {
//         NameIterator iterator = new NameIterator("segment.");
//         assertEquals("segment", iterator.getNextSegment(), "First call returns the non‑empty segment before the trailing dot");
//         iterator.next();
//         assertEquals("", iterator.getNextSegment(), "Second call returns the empty segment after the trailing dot");
//         iterator.next();
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "Third call after the empty trailing segment must throw");
//     }

//     @Test
//     void mixedDelimitersSequence() {
//         NameIterator iterator = new NameIterator("a..b...c");
//         // Expected sequence: a, "", b, "", "", c
//         String[] expected = { "a", "", "b", "", "", "c" };
//         for (String exp : expected) {
//             assertEquals(exp, iterator.getNextSegment(), "Expected segment '" + exp + "' in mixed delimiter scenario");
//             iterator.next();
//         }
//         // After the last segment there should be no further segment
//         assertThrows(NoSuchElementException.class, iterator::getNextSegment, "After all segments have been consumed, getNextSegment() must throw");
//     }

//     @Test
//     void maxLengthSegmentFollowedByEmptySegment() {
//         String maxSegment = repeat('X', NameIterator.MAX_LENGTH);
//         NameIterator iterator = new NameIterator(maxSegment + ".");
//         assertEquals(maxSegment, iterator.getNextSegment(), "First call must return the MAX_LENGTH‑sized segment");
//         iterator.next();
//         assertEquals("", iterator.getNextSegment(), "Second call must return the empty trailing segment");
//     }

//     @Test
//     void nullNameThrowsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(null), "Passing null to the constructor must throw IllegalArgumentException");
//         assertTrue(ex.getMessage().contains("null") || ex.getMessage().contains("illegal"), "Exception message should indicate a null argument problem");
//     }
}