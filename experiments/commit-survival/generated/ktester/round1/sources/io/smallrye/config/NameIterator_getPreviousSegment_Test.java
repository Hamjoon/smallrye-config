package io.smallrye.config;

import java.util.NoSuchElementException;

// @ExtendWith(MockitoExtension.class)
class NameIterator_getPreviousSegment_Test {

    /**
     * Maximum allowed length for a name.
     */
    public static final int MAX_LENGTH = 1024;

    private final String name;

    /**
     * Cursor position – index between characters (0 … name.length()).
     */
    private int pos;

//     static Stream<Arguments> basicDelimiterProvider() {
//         return Stream.of(Arguments.of("segment", "segment"), Arguments.of("first.second", "second"), Arguments.of("first.second.third", "third"));
//     }

//     static Stream<Arguments> consecutiveDelimitersProvider() {
//         return Stream.of(Arguments.of("a..b", "b"), Arguments.of("a..", ""));
//     }

//     static Stream<Arguments> leadingDelimiterProvider() {
//         return Stream.of(Arguments.of(".start", "start"), Arguments.of(".", ""));
//     }

    /**
     * Moves the cursor to the start of the name.
     */
    public void goToStart() {
        this.pos = 0;
    }

    /**
     * Moves the cursor to the end of the name.
     */
    public void goToEnd() {
        this.pos = name.length();
    }

    /**
     * Returns the next segment and leaves the cursor positioned at the delimiter
     * that follows the segment (or at the end of the string).
     *
     * @return the next segment
     * @throws NoSuchElementException if the cursor is already at the end
     */
    public String getNextSegment() {
        if (pos >= name.length()) {
            throw new NoSuchElementException("No next segment – already at the end");
        }
        // Empty segment (consecutive delimiters or leading delimiter)
        if (name.charAt(pos) == '.') {
            // cursor stays at the delimiter; the empty segment is represented by ""
            return "";
        }
        // Quoted segment
        if (name.charAt(pos) == '"') {
            int close = name.indexOf('"', pos + 1);
            if (close == -1) {
                throw new IllegalArgumentException("Unclosed quoted segment");
            }
            String segment = name.substring(pos + 1, close);
            // cursor positioned at the character right after the closing quote
            pos = close + 1;
            return segment;
        }
        // Unquoted segment
        int start = pos;
        while (pos < name.length() && name.charAt(pos) != '.') {
            pos++;
        }
        // cursor now points at the delimiter (or at the end)
        return name.substring(start, pos);
    }

    /**
     * Moves the cursor past the next segment (including any surrounding delimiter)
     * without returning the segment.
     *
     * <p>
     * If the cursor is currently positioned on a delimiter, the delimiter is
     * skipped first.
     * </p>
     */
    public void next() {
        // Skip a leading delimiter, if any
        if (pos < name.length() && name.charAt(pos) == '.') {
            pos++;
        }
        if (pos >= name.length()) {
            // nothing to move over
            return;
        }
        // Skip the next segment
        if (name.charAt(pos) == '"') {
            int close = name.indexOf('"', pos + 1);
            if (close == -1) {
                throw new IllegalArgumentException("Unclosed quoted segment");
            }
            // after the closing quote
            pos = close + 1;
        } else {
            while (pos < name.length() && name.charAt(pos) != '.') {
                pos++;
            }
        }
        // The cursor now points at the delimiter that follows the segment (or at the end)
    }

    /**
     * Moves the cursor to the position after the previous segment (i.e. before the
     * delimiter that separates it from the current segment). If the iterator is
     * already at the start, the method does nothing.
     */
    public void previous() {
        if (pos == 0) {
            return;
        }
        // If we are currently on a delimiter, step back over it first
        if (name.charAt(pos - 1) == '.') {
            pos--;
            if (pos == 0) {
                return;
            }
        }
        // At this point {@code pos} is just after a segment (or after a closing quote)
        int end = pos;
        int start = end - 1;
        while (start > 0 && name.charAt(start - 1) != '.') {
            start--;
        }
        // Position the cursor after the previous segment
        pos = (start > 0) ? start - 1 : 0;
    }

    /**
     * Returns the segment that precedes the current cursor position without
     * changing the iterator state.
     *
     * @return the previous segment
     * @throws NoSuchElementException if there is no previous segment
     */
    public String getPreviousSegment() {
        if (pos == 0) {
            throw new NoSuchElementException("No previous segment – iterator is at the start");
        }
        // Empty segment – the character directly before the cursor is a delimiter
        if (name.charAt(pos - 1) == '.') {
            return "";
        }
        // Find the start of the segment that ends at {@code pos}
        int end = pos;
        int start = end - 1;
        while (start > 0 && name.charAt(start - 1) != '.') {
            start--;
        }
        // Quoted segment – strip surrounding quotes
        if (name.charAt(start) == '"' && name.charAt(end - 1) == '"') {
            return name.substring(start + 1, end - 1);
        }
        return name.substring(start, end);
    }

    /**
     * Returns the index of the next delimiter (or {@code name.length()} if none).
     */
    public int getNextEnd() {
        int i = pos;
        while (i < name.length() && name.charAt(i) != '.') {
            i++;
        }
        return i;
    }

    /**
     * Returns the start index of the previous segment (or {@code 0} if none).
     */
    public int getPreviousStart() {
        if (pos == 0) {
            return 0;
        }
        int end = pos;
        if (name.charAt(end - 1) == '.') {
            // empty segment
            return end - 1;
        }
        int start = end - 1;
        while (start > 0 && name.charAt(start - 1) != '.') {
            start--;
        }
        return start;
    }

//     @Test
//     void getPreviousSegmentAfterNext() {
//         NameIterator it = new NameIterator("foo.bar");
//         // move to first segment ("foo")
//         assertEquals("foo", it.getNextSegment());
//         // now the iterator is positioned after the first segment.
//         // The previous segment should be "foo".
//         assertEquals("foo", it.getPreviousSegment());
//         // calling it again must return the same value and must not move the iterator
//         assertEquals("foo", it.getPreviousSegment());
//         // the next segment is still the second one
//         assertEquals("bar", it.getNextSegment());
//     }

//     @Test
//     void getPreviousSegmentWhenStartedAtEnd() {
//         NameIterator it = new NameIterator("alpha.beta.gamma", true);
//         // iterator is at the end, so previous segment should be the last one
//         assertEquals("gamma", it.getPreviousSegment());
//         // subsequent calls must be idempotent
//         assertEquals("gamma", it.getPreviousSegment());
//         // moving backwards once should now point to "beta"
//         it.previous();
//         assertEquals("beta", it.getPreviousSegment());
//     }

//     @Test
//     void getPreviousSegmentWithQuotedSegment() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         // first segment
//         assertEquals("one", it.getNextSegment());
//         // move to the quoted segment (the iterator is now positioned after it)
//         it.next();
//         assertEquals("two.three", it.getPreviousSegment());
//         // ensure the iterator state has not changed
//         assertEquals("four", it.getNextSegment());
//     }

//     @Test
//     void getPreviousSegmentIdempotentWithoutStateChange() {
//         NameIterator it = new NameIterator("a.b.c");
//         // now after "a"
//         it.next();
//         // should be "a"
//         String prev = it.getPreviousSegment();
//         for (int i = 0; i < 5; i++) {
//             assertEquals(prev, it.getPreviousSegment(), "Repeated calls must return the same value");
//         }
//         // iterator should still be able to move forward correctly
//         assertEquals("b", it.getNextSegment());
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=''{1}''")
//     @MethodSource("basicDelimiterProvider")
//     void getPreviousSegmentBasicDelimiter(String name, String expected) {
//         NameIterator it = new NameIterator(name);
//         // position after the last character
//         it.goToEnd();
//         assertEquals(expected, it.getPreviousSegment(), () -> "Previous segment of '" + name + "' should be '" + expected + "'");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=''{1}''")
//     @MethodSource("consecutiveDelimitersProvider")
//     void getPreviousSegmentConsecutiveDelimiters(String name, String expected) {
//         NameIterator it = new NameIterator(name);
//         it.goToEnd();
//         assertEquals(expected, it.getPreviousSegment(), () -> "Previous segment of '" + name + "' should be '" + expected + "'");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=''{1}''")
//     @MethodSource("leadingDelimiterProvider")
//     void getPreviousSegmentLeadingDelimiter(String name, String expected) {
//         NameIterator it = new NameIterator(name);
//         it.goToEnd();
//         assertEquals(expected, it.getPreviousSegment(), () -> "Previous segment of '" + name + "' should be '" + expected + "'");
//     }

//     @Test
//     void getPreviousSegmentTrailingDelimiter() {
//         NameIterator it = new NameIterator("end.");
//         it.goToEnd();
//         assertEquals("", it.getPreviousSegment(), "Previous segment of a name ending with a delimiter must be empty");
//     }

//     @Test
//     void getPreviousSegmentNoPreviousThrows() {
//         NameIterator it = new NameIterator("single");
//         // explicitly at the beginning
//         it.goToStart();
//         assertThrows(NoSuchElementException.class, it::getPreviousSegment, "Calling getPreviousSegment() at the start of a single‑segment name must throw NoSuchElementException");
//     }

//     @Test
//     void getPreviousSegmentEmptyNameThrows() {
//         NameIterator it = new NameIterator("");
//         // end == start for an empty name
//         it.goToEnd();
//         assertThrows(NoSuchElementException.class, it::getPreviousSegment, "Empty name should cause NoSuchElementException when getPreviousSegment() is invoked");
//     }

//     @Test
//     void getPreviousSegmentMaximumLength() {
//         // Build a string of exactly MAX_LENGTH 'A's
//         String max = "A".repeat(NameIterator.MAX_LENGTH);
//         NameIterator it = new NameIterator(max);
//         it.goToEnd();
//         assertEquals(max, it.getPreviousSegment(), "Name of length MAX_LENGTH should be returned unchanged");
//     }

//     @Test
//     void getPreviousSegmentExceedsMaximumLengthThrows() {
//         // Build a string of MAX_LENGTH + 1 characters
//         String tooLong = "A".repeat(NameIterator.MAX_LENGTH + 1);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
//             NameIterator it = new NameIterator(tooLong);
//             // force any lazy validation
//             it.goToEnd();
//             it.getPreviousSegment();
//         }, "Name longer than MAX_LENGTH must cause IllegalArgumentException");
//         // Verify that the message mentions a length constraint
//         assertTrue(thrown.getMessage().contains("MAX_LENGTH") || thrown.getMessage().contains("length"), "Exception message should indicate a length violation");
//     }
}