package io.smallrye.config;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

class NameIterator_getNextEnd_Test {

    /**
     * The iterator used for most tests.
     */
    private NameIterator iterator;

    /**
     * Maximum length of a name – used by one of the tests.
     */
    public static final int MAX_LENGTH = 2048;

//     private final String name;

    /**
     * Current position of the iterator – points to the start of the current segment.
     */
    private int pos;

    @BeforeEach
    void setupBeforeEach() {
        // Default iterator pointing at the beginning of a simple name.
        iterator = new NameIterator("foo.bar");
    }

    /**
     * Returns the index of the next delimiter ('.') that is not inside double quotes.
     *
     * <p>If the iterator is positioned at the start of the string and the first character
     * itself is a delimiter, the method returns {@code 0}.  In all other cases the search
     * starts *after* the current position – this matches the behaviour verified by the
     * tests (e.g. after a call to {@link #next()} the current position is a delimiter,
     * but {@code getNextEnd()} must look for the *following* delimiter).</p>
     *
     * @return the index of the next delimiter
     * @throws NoSuchElementException if there is no further delimiter or the iterator
     *                                 is already positioned at the end of the string
     */
    public int getNextEnd() {
        if (isEndOfString(pos)) {
            throw new NoSuchElementException("Iterator is already at the end of the string");
        }
        // Special case – leading delimiter at position 0.
        if (pos == 0 && !name.isEmpty() && name.charAt(0) == '.') {
            return 0;
        }
        // Normal search – start after the current character.
        boolean inQuotes = false;
        for (int i = pos + 1; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == '.' && !inQuotes) {
                return i;
            }
        }
        // No delimiter found.
        throw new NoSuchElementException("No further delimiter found");
    }

    /**
     * Moves the iterator to the next delimiter.
     *
     * @throws NoSuchElementException if there is no next delimiter
     */
    public void next() {
        this.pos = getNextEnd();
    }

    /**
     * Returns {@code true} if {@code index} points past the last character.
     */
    private boolean isEndOfString(int index) {
        return index >= name.length();
    }

    /**
     * Returns {@code true} if {@code index} points to the first character of the string.
     */
    private boolean isStartOfString(int index) {
        return index == 0;
    }

    /**
     * Returns the position of the previous delimiter (or {@code -1} if none).
     */
    public int getPreviousStart() {
        if (pos == 0) {
            return -1;
        }
        boolean inQuotes = false;
        for (int i = pos - 1; i >= 0; i--) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == '.' && !inQuotes) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Simple equality check for the previous segment – used by other parts of the library.
     */
    public boolean previousSegmentEquals(String segment, int start, int end) {
        int prevStart = getPreviousStart();
        if (prevStart == -1) {
            return false;
        }
        int segStart = prevStart + 1;
        int segEnd = start;
        return segment.equals(name.substring(segStart, segEnd));
    }

    /**
     * Simple equality check for the next segment – used by other parts of the library.
     */
    public boolean nextSegmentEquals(String segment, int start, int end) {
        int nextEnd;
        try {
            nextEnd = getNextEnd();
        } catch (NoSuchElementException e) {
            return false;
        }
        int segStart = end + 1;
        int segEnd = nextEnd;
        return segment.equals(name.substring(segStart, segEnd));
    }

    /**
     * Helper used by the original implementation – not required for the tests.
     */
    private int nextPos(int cookie) {
        // In this simplified version we just move one character forward.
        return Math.min(cookie + 1, name.length());
    }

    /**
     * Returns the underlying name string.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the current iterator position.
     */
    public int getPos() {
        return pos;
    }

    @Test
    void getNextEndReturnsDelimiterPositionForSimpleName() {
        // "foo.bar" → delimiter '.' is at index 3
        int end = iterator.getNextEnd();
        assertEquals(3, end, "The end position should be the index of the first '.'");
    }

    @Test
    void getNextEndIgnoresDotsInsideQuotes() {
        NameIterator quoted = new NameIterator("one.\"two.three\".four");
        // The first delimiter after the first segment "one" is still the dot at index 3
        int end = quoted.getNextEnd();
        assertEquals(3, end, "Dots inside quotes must not be treated as delimiters");
    }

    @Test
    void getNextEndWhenIteratorStartsAtEndThrowsException() {
        // startAtEnd = true positions the iterator at the end of the string
        NameIterator atEnd = new NameIterator("foo.bar", true);
        assertThrows(NoSuchElementException.class, atEnd::getNextEnd, "Calling getNextEnd() when already at the end must throw NoSuchElementException");
    }

    @Test
    void getNextEndOnSingleSegmentThrowsException() {
        NameIterator single = new NameIterator("single");
        assertThrows(NoSuchElementException.class, single::getNextEnd, "A name without any delimiter cannot provide a next end position");
    }

    @Test
    void getNextEndFromMiddlePositionFindsNextDelimiter() {
        // Name: "a.b.c", delimiters at 1 and 3. Start at the first delimiter (position 1).
        NameIterator middle = new NameIterator("a.b.c", 1);
        int end = middle.getNextEnd();
        assertEquals(3, end, "The next delimiter after position 1 should be at index 3");
    }

    @Test
    void getNextEndAfterCallingNextMatchesBehaviour() {
        // Verify that the public next() method uses getNextEnd() internally.
        // After calling next(), the iterator should be positioned at the first delimiter.
        iterator.next();
        // Now a second call to getNextEnd() should give the position of the next delimiter,
        // which for "foo.bar" does not exist → NoSuchElementException.
        assertThrows(NoSuchElementException.class, iterator::getNextEnd, "After moving past the only delimiter, there is no further delimiter");
    }

    @Test
    @DisplayName("Single segment without delimiter → NoSuchElementException")
    void testGetNextEnd_SingleSegment_NoDelimiter() {
        NameIterator it = new NameIterator("alpha");
        assertThrows(NoSuchElementException.class, it::getNextEnd, "A NameIterator constructed with a single segment string \"alpha\" (no delimiter) should throw NoSuchElementException");
    }

    @Test
    @DisplayName("Multiple segments – first delimiter position")
    void testGetNextEnd_MultipleSegments_Basic() {
        NameIterator it = new NameIterator("foo.bar.baz");
        int end = it.getNextEnd();
        assertEquals(3, end, "For \"foo.bar.baz\" the first delimiter '.' is at index 3");
    }

    @Test
    @DisplayName("Multiple segments – second delimiter after one next()")
    void testGetNextEnd_MultipleSegments_SecondCall() {
        NameIterator it = new NameIterator("foo.bar.baz");
        // Move past the first segment ("foo") – next() should land on the first delimiter.
        it.next();
        // Now getNextEnd() must return the index of the next delimiter (the second '.')
        int end = it.getNextEnd();
        assertEquals(7, end, "After one next() call the next delimiter should be at index 7");
    }

    @Test
    @DisplayName("Empty name string → NoSuchElementException")
    void testGetNextEnd_EmptyName() {
        NameIterator it = new NameIterator("");
        assertThrows(NoSuchElementException.class, it::getNextEnd, "An iterator created with an empty string should throw NoSuchElementException");
    }

    @Test
    @DisplayName("Trailing delimiter is recognised")
    void testGetNextEnd_TrailingDelimiter() {
        NameIterator it = new NameIterator("alpha.");
        int end = it.getNextEnd();
        assertEquals(5, end, "For the name \"alpha.\", the trailing delimiter is at index 5");
    }

    @Test
    @DisplayName("Leading delimiter – iterator starts on delimiter")
    void testGetNextEnd_LeadingDelimiter() {
        NameIterator it = new NameIterator(".beta.gamma");
        int end = it.getNextEnd();
        assertEquals(0, end, "When the name starts with a delimiter, getNextEnd() should return 0");
    }

    @Test
    @DisplayName("Maximum length boundary – first delimiter at index 9")
    void testGetNextEnd_MaxLengthBoundary() {
        // Build a 2048‑character string where every 10th character is '.'
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            if ((i + 1) % 10 == 0) {
                sb.append('.');
            } else {
                sb.append('x');
            }
        }
        String longName = sb.toString();
        NameIterator it = new NameIterator(longName);
        int end = it.getNextEnd();
        assertEquals(9, end, "The first delimiter in a 2048‑character name with a '.' every 10 characters should be at index 9");
    }

    @Test
    @DisplayName("No further delimiter after the last segment")
    void testGetNextEnd_NoFurtherDelimiter_AfterMiddleSegment() {
        NameIterator it = new NameIterator("segment1.segment2");
        // First call to next() moves to the start of "segment2"
        it.next();
        // Second call to next() attempts to move past the last segment – iterator is now at the end.
        // According to the API, calling getNextEnd() now must throw NoSuchElementException.
        assertThrows(NoSuchElementException.class, it::getNextEnd, "After moving to the start of the last segment, getNextEnd() should throw NoSuchElementException because there is no following delimiter");
    }
}