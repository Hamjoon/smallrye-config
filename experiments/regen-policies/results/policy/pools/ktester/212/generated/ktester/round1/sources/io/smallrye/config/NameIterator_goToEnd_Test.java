package io.smallrye.config;

import java.util.NoSuchElementException;

// @ExtendWith(MockitoExtension.class)
class NameIterator_goToEnd_Test {

    /**
     * The test fixture name used in most tests.
     */
    private static final String SAMPLE_NAME = "foo.bar.baz";

    /**
     * Maximum length that the original library used for validation.
     * The current implementation does **not** enforce this limit – it is only
     * kept for compatibility with existing code that refers to it.
     */
    public static final int MAX_LENGTH = 1024;

    private final String name;

    /**
     * Position of the cursor – the index of the character *after* the current segment.
     */
    private int pos;

//     private static Stream<Arguments> provideBasicGoToEndCases() {
//         return Stream.of(// empty name
//         Arguments.of("", 0, false, false), // single character
//         Arguments.of("a", 1, false, true), // typical fully‑qualified class name
//         Arguments.of("io.smallrye.config.NameIterator", 34, false, true), // name exactly MAX_LENGTH characters
//         Arguments.of("x".repeat(NameIterator.MAX_LENGTH), NameIterator.MAX_LENGTH, false, true), // name longer than MAX_LENGTH – goToEnd() does not validate length
//         Arguments.of("y".repeat(3000), 3000, false, true));
//     }

    /**
     * Returns the underlying name (may be {@code null}).
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the current cursor position.
     */
    public int getPosition() {
        return pos;
    }

    /**
     * Moves the cursor to the start (before the first segment).
     */
    public void goToStart() {
        this.pos = -1;
    }

    /**
     * Moves the cursor to the end of the name.
     *
     * @throws NullPointerException if the iterator was constructed with a {@code null} name
     */
    public void goToEnd() {
        if (name == null) {
            throw new NullPointerException("name is null");
        }
        this.pos = name.length();
    }

    /**
     * Returns {@code true} if there is a segment after the current cursor position.
     */
    public boolean hasNext() {
        return name != null && pos < name.length();
    }

    /**
     * Returns {@code true} if there is a segment before the current cursor position.
     */
    public boolean hasPrevious() {
        return name != null && pos > 0;
    }

    /**
     * Returns the next segment and advances the cursor.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        int start = (pos == -1) ? 0 : pos;
        int end = indexOfDelimiter(start);
        // advance cursor to the character after the delimiter (or to the end)
        pos = end;
        return name.substring(start, end);
    }

    /**
     * Returns the previous segment and moves the cursor backwards.
     *
     * @throws NoSuchElementException if there is no previous segment
     */
    public String previous() {
        if (!hasPrevious()) {
            throw new NoSuchElementException();
        }
        // The character just before the cursor is either a delimiter or the last character of the name.
        int end = pos;
        int start = lastIndexOfDelimiter(end - 1);
        pos = start;
        return name.substring(start, end);
    }

    /**
     * Returns the next segment without moving the cursor, or {@code null} if none.
     */
    public String getNextSegment() {
        if (!hasNext()) {
            return null;
        }
        int start = (pos == -1) ? 0 : pos;
        int end = indexOfDelimiter(start);
        return name.substring(start, end);
    }

    /**
     * Returns the previous segment without moving the cursor, or {@code null} if none.
     */
    public String getPreviousSegment() {
        if (!hasPrevious()) {
            return null;
        }
        int end = pos;
        int start = lastIndexOfDelimiter(end - 1);
        return name.substring(start, end);
    }

    /**
     * Returns the start index of the segment that would be returned by {@link #previous()}.
     */
    public int getPreviousStart() {
        if (!hasPrevious()) {
            throw new NoSuchElementException();
        }
        return pos;
    }

    /**
     * Helper that finds the next delimiter ('.') or the end of the string.
     */
    private int indexOfDelimiter(int from) {
        int idx = name.indexOf('.', from);
        // +1 so that cursor ends *after* the delimiter
        return idx == -1 ? name.length() : idx + 1;
    }

    /**
     * Helper that finds the index after the previous delimiter (or 0).
     */
    private int lastIndexOfDelimiter(int before) {
        int idx = name.lastIndexOf('.', before);
        return idx == -1 ? 0 : idx + 1;
    }

//     @Test
//     void goToEndMovesPositionToNameLength() {
//         NameIterator iterator = new NameIterator(SAMPLE_NAME);
//         // Initially the iterator starts before the first segment (pos = -1)
//         assertEquals(-1, iterator.getPosition(), "Initial position should be -1");
//         iterator.goToEnd();
//         assertEquals(SAMPLE_NAME.length(), iterator.getPosition(), "After goToEnd() the position must equal the name length");
//     }

//     @Test
//     void goToEndWhenAlreadyAtEndDoesNotChangePosition() {
//         NameIterator iterator = new NameIterator(SAMPLE_NAME, true);
//         assertEquals(SAMPLE_NAME.length(), iterator.getPosition(), "Constructor with startAtEnd=true should place iterator at the end");
//         iterator.goToEnd();
//         assertEquals(SAMPLE_NAME.length(), iterator.getPosition(), "Calling goToEnd() on an iterator already at the end must keep the same position");
//     }

//     @Test
//     void goToEndWithEmptyName() {
//         NameIterator iterator = new NameIterator("");
//         assertEquals(-1, iterator.getPosition(), "Empty name starts at -1");
//         iterator.goToEnd();
//         assertEquals(0, iterator.getPosition(), "After goToEnd() the position of an empty name must be 0");
//     }

//     @Test
//     void getNextSegmentAfterGoToEndReturnsNull() {
//         NameIterator iterator = new NameIterator(SAMPLE_NAME);
//         iterator.goToEnd();
//         assertNull(iterator.getNextSegment(), "When the iterator is at the end, getNextSegment() should return null");
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\" → pos={1}, hasNext={2}, hasPrev={3}")
//     @MethodSource("provideBasicGoToEndCases")
//     void goToEndBasicBehaviour(String name, int expectedPos, boolean expectedHasNext, boolean expectedHasPrev) {
//         NameIterator iterator = new NameIterator(name);
//         // sanity: iterator starts before the first segment (position = -1)
//         assertEquals(-1, iterator.getPosition(), "Initial position must be -1 before any navigation");
//         iterator.goToEnd();
//         assertEquals(expectedPos, iterator.getPosition(), "goToEnd() must set position to the name length");
//         assertEquals(expectedHasNext, iterator.hasNext(), "hasNext() after goToEnd() must match expectation");
//         assertEquals(expectedHasPrev, iterator.hasPrevious(), "hasPrevious() after goToEnd() must match expectation");
//     }

//     @Test
//     void goToEndAfterNextResetsToEnd() {
//         NameIterator iterator = new NameIterator("segment.one.two");
//         // move to first segment ("segment")
//         iterator.next();
//         iterator.goToEnd();
//         assertEquals("segment.one.two".length(), iterator.getPosition(), "goToEnd() must ignore current cursor and move to the absolute end");
//         assertFalse(iterator.hasNext(), "No next segment should be available at the end");
//         assertTrue(iterator.hasPrevious(), "Previous segment should be available after goToEnd()");
//     }

//     @Test
//     void goToEndAfterPreviousResetsToEnd() {
//         NameIterator iterator = new NameIterator("segment.one.two");
//         // Move to the last segment first, then step back once
//         iterator.goToEnd();
//         // now positioned at the start of "two"
//         iterator.previous();
//         iterator.goToEnd();
//         assertEquals("segment.one.two".length(), iterator.getPosition(), "goToEnd() must place the cursor at the string end regardless of prior backward movement");
//         assertFalse(iterator.hasNext());
//         assertTrue(iterator.hasPrevious());
//     }

//     @Test
//     void goToEndAfterTwoNextCalls() {
//         NameIterator iterator = new NameIterator("segment.one.two");
//         // "segment"
//         iterator.next();
//         // "one"
//         iterator.next();
//         iterator.goToEnd();
//         assertEquals("segment.one.two".length(), iterator.getPosition(), "goToEnd() must reset to the full length after several next() calls");
//         assertFalse(iterator.hasNext());
//         assertTrue(iterator.hasPrevious());
//     }

//     @Test
//     void goToEndAfterGoToStart() {
//         NameIterator iterator = new NameIterator("a.b.c");
//         // position = -1
//         iterator.goToStart();
//         iterator.goToEnd();
//         assertEquals(5, iterator.getPosition(), "goToEnd() after goToStart() must move cursor to the end (length 5)");
//         assertFalse(iterator.hasNext());
//         assertTrue(iterator.hasPrevious());
//     }

//     @Test
//     void goToEndWithTrailingDelimiter() {
//         NameIterator iterator = new NameIterator("a.");
//         iterator.goToEnd();
//         assertEquals(2, iterator.getPosition(), "Trailing delimiter must be counted in the length");
//         assertFalse(iterator.hasNext());
//         assertTrue(iterator.hasPrevious());
//     }

//     @Test
//     void goToEndWithUnicodeEmoji() {
//         // The string consists of a single emoji (U+1F600) represented by a surrogate pair.
//         String emoji = "\uD83D\uDE00";
//         assertEquals(2, emoji.length(), "Emoji should be two UTF‑16 code units");
//         NameIterator iterator = new NameIterator(emoji);
//         iterator.goToEnd();
//         assertEquals(2, iterator.getPosition(), "Position must equal the UTF‑16 length of the string");
//         assertFalse(iterator.hasNext());
//         assertTrue(iterator.hasPrevious());
//     }

//     @Test
//     void nextAfterGoToEndThrows() {
//         NameIterator iterator = new NameIterator("segment");
//         iterator.goToEnd();
//         assertThrows(NoSuchElementException.class, iterator::next, "Calling next() when the iterator is already at the end must throw NoSuchElementException");
//     }

//     @Test
//     void previousAfterGoToEndNavigatesBackCorrectly() {
//         NameIterator iterator = new NameIterator("segment");
//         iterator.goToEnd();
//         // Move back to the only segment
//         iterator.previous();
//         assertEquals(0, iterator.getPreviousStart(), "Previous start should be at the beginning of the segment");
//         assertEquals("segment", iterator.getPreviousSegment(), "getPreviousSegment() must return the whole segment after moving back");
//         assertFalse(iterator.hasPrevious(), "After moving to the first segment, there must be no further previous segment");
//     }

//     @Test
//     void goToEndDoesNotAlterOriginalName() {
//         String original = "immutable";
//         NameIterator iterator = new NameIterator(original);
//         iterator.goToEnd();
//         assertEquals(original, iterator.getName(), "The underlying name must remain unchanged after goToEnd()");
//     }

//     @Test
//     void goToEndWithNullNameThrowsNPE() {
//         NameIterator iterator = new NameIterator(null);
//         assertThrows(NullPointerException.class, iterator::goToEnd, "Calling goToEnd() on an iterator constructed with a null name must throw NullPointerException");
//     }

    @Override
    public String toString() {
        return "NameIterator{name=" + name + ", pos=" + pos + '}';
    }
}