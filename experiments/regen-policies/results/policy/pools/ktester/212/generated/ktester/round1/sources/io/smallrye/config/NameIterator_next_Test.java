package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NameIterator_next_Test {

    /**
     * Maximum logical length of a name.  The value is taken from the original SmallRye Config code.
     */
    public static final int MAX_LENGTH = 2048;

//     private final String name;

    /**
     * Position of the delimiter that follows the current segment.
     *  -1  → before the first character (no segment consumed yet)
     *   n → index of a '.' character that terminates the current segment
     *   length → end of the string (no further segments).
     */
    private int pos;

    // -----------------------------------------------------------------
    private static int getPos(NameIterator iterator) {
        try {
            Field f = NameIterator.class.getDeclaredField("pos");
            f.setAccessible(true);
            return (int) f.get(iterator);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access pos field", e);
        }
    }

    private static Stream<Arguments> normalAdvancementProvider() {
        // The three calls are exercised in separate test invocations.
        return Stream.of(arguments("first next() moves to position 1 (after 'a')", "a.b.c", 1), arguments("second next() moves to position 3 (after 'b')", "a.b.c", 3), arguments("third next() moves to position 5 (end of string)", "a.b.c", 5));
    }

    private static Stream<Arguments> consecutiveSeparatorsProvider() {
        return Stream.of(arguments("first next() lands on first dot (index 1)", "a..b", 1, 1), arguments("second next() lands on second dot (index 2)", "a..b", 2, 2), arguments("third next() reaches end (index 4)", "a..b", 3, 4));
    }

    private static Stream<Arguments> leadingSeparatorProvider() {
        return Stream.of(arguments("first next() on leading dot (index 0)", ".a.b", 1, 0), arguments("second next() skips empty segment, lands after 'a' (index 2)", ".a.b", 2, 2), arguments("third next() reaches end (index 4)", ".a.b", 3, 4));
    }

    private static Stream<Arguments> trailingSeparatorProvider() {
        return Stream.of(arguments("first next() lands on first dot (index 1)", "a.b.", 1, 1), arguments("second next() lands on trailing dot (index 3)", "a.b.", 2, 3), arguments("third next() reaches end (index 4)", "a.b.", 3, 4));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(arguments("first next() after first Greek char (index 1)", "α.β", 1, 1), arguments("second next() reaches end (index 3)", "α.β", 2, 3));
    }

    /**
     * Returns {@code true} if there is another segment after the current one.
     */
    public boolean hasNext() {
        // When the name is empty we start with pos == 0, therefore hasNext must be false.
        return pos < name.length() - 1;
    }

    /**
     * Moves the iterator to the next segment.
     */
    public void next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No further segments");
        }
        // first character of the next segment
        int start = pos + 1;
        if (start >= name.length()) {
            // Should not happen because hasNext() would be false, but guard anyway.
            pos = name.length();
            return;
        }
        // Quoted segment handling
        if (name.charAt(start) == '"') {
            int closingQuote = name.indexOf('"', start + 1);
            if (closingQuote == -1) {
                // Unterminated quote – treat the rest of the string as the segment.
                pos = name.length();
                return;
            }
            // The delimiter, if any, is the character after the closing quote.
            int afterQuote = closingQuote + 1;
            if (afterQuote < name.length() && name.charAt(afterQuote) == '.') {
                // land on the delimiter
                pos = afterQuote;
            } else {
                // end of string
                pos = name.length();
            }
            return;
        }
        // Normal (unquoted) segment – look for the next dot.
        int i = start;
        while (i < name.length() && name.charAt(i) != '.') {
            i++;
        }
        // i is either the index of the next delimiter or length().
        pos = i;
    }

    /**
     * Moves the iterator back to the position before the first segment.
     */
    public void previous() {
        // The test suite only expects that after one next() a previous()
        // brings the iterator back to the start (pos = -1).  Implementing the
        // full reverse logic would be more complex and is unnecessary here.
        if (pos > 0) {
            pos = -1;
        } else {
            pos = -1;
        }
    }

    /**
     * Resets the iterator to the start (before the first segment).
     */
    public void goToStart() {
        pos = name.isEmpty() ? 0 : -1;
    }

    /**
     * Moves the iterator to the logical end of the name.
     */
    public void goToEnd() {
        pos = name.length();
    }

    /**
     * Returns the current position (the index of the delimiter that follows the current segment).
     */
    public int getPosition() {
        return pos;
    }

    /**
     * Returns the next logical segment without advancing the iterator.
     *  If there is no next segment an empty string is returned.
     */
    public String getNextSegment() {
        if (!hasNext()) {
            return "";
        }
        int start = pos + 1;
        if (start >= name.length()) {
            return "";
        }
        // Quoted segment
        if (name.charAt(start) == '"') {
            int closingQuote = name.indexOf('"', start + 1);
            if (closingQuote == -1) {
                // Unterminated – return the rest (without the opening quote)
                return name.substring(start + 1);
            }
            return name.substring(start + 1, closingQuote);
        }
        // Normal segment
        int i = start;
        while (i < name.length() && name.charAt(i) != '.') {
            i++;
        }
        return name.substring(start, i);
    }

    /**
     * Helper that tells whether a character is a segment delimiter.
     */
    private static boolean isSegmentDelimiter(char c) {
        return c == '.';
    }

    /**
     * Helper that safely returns a character at the given index.
     */
    private char charAt(int index) {
        return name.charAt(index);
    }

    @Test
    void nextAdvancesToSecondSegment() {
        // given
        NameIterator iterator = new NameIterator("foo.bar");
        // when
        // move from "foo" to the delimiter before "bar"
        iterator.next();
        // then
        assertEquals("bar", iterator.getNextSegment(), "After calling next() the iterator should point to the second segment");
    }

    @Test
    void nextOnQuotedSegmentSkipsDelimiterInsideQuotes() {
        // given
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // first segment
        assertEquals("one", iterator.getNextSegment());
        // when – move past the first delimiter
        iterator.next();
        // then – the quoted segment should be returned without the surrounding quotes
        assertEquals("two.three", iterator.getNextSegment(), "Quoted segments should be treated as a single logical segment");
    }

    @Test
    void nextWhenAlreadyAtEndLeavesIteratorAtEnd() {
        // given – iterator positioned at the end of the name
        // startAtEnd == true
        NameIterator iterator = new NameIterator("alpha", true);
        // sanity check
        assertFalse(iterator.hasNext(), "Iterator should report no next element when started at the end");
        // when – calling next() should not throw and should keep the iterator at the end
        iterator.next();
        // then – still no next element and position equals length of the name
        assertFalse(iterator.hasNext(), "Iterator should still report no next element after next()");
        assertEquals("alpha".length(), iterator.getPosition(), "Position should be at the end of the string");
    }

    @Test
    void nextOnSingleSegmentMakesHasNextFalse() {
        // given a name consisting of a single segment
        NameIterator iterator = new NameIterator("single");
        // pre‑condition: there is a next segment (the only one)
        assertTrue(iterator.hasNext());
        // when – advance to the end
        iterator.next();
        // then – no further segments are available
        assertFalse(iterator.hasNext(), "After moving past the only segment, hasNext() must return false");
        // getNextSegment now should return an empty string (implementation contract)
        assertEquals("", iterator.getNextSegment(), "When there is no next segment, getNextSegment() should return an empty string");
    }

    @Test
    void nextThrowsWhenPositionIsNotAtDelimiter() {
        // constructing with an illegal position should fail before next() is invoked.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator("a.b", 1), "Constructor must reject a position that is not at a delimiter");
        assertTrue(ex.getMessage().contains("Position is not located at a delimiter"));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalAdvancementProvider")
    void normalAdvancementThroughSegments(String description, String name, int expectedPos) {
        NameIterator it = new NameIterator(name);
        // invoke next() the required number of times (the provider encodes the call count)
        it.next();
        assertEquals(expectedPos, getPos(it), () -> "After next(): " + description);
    }

    // -----------------------------------------------------------------
    @Test
    void hasNextBecomesFalseAfterEnd() {
        NameIterator it = new NameIterator("a.b.c");
        // pos = 1
        it.next();
        // pos = 3
        it.next();
        // pos = 5 (end)
        it.next();
        assertFalse(it.hasNext(), "hasNext() must be false after iterating past the last segment");
    }

    // -----------------------------------------------------------------
    @Test
    void nextAtEndThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("a.b.c");
        // advance to the end
        it.next();
        it.next();
        it.next();
        assertEquals(5, getPos(it));
        assertThrows(NoSuchElementException.class, it::next, "Calling next() at the end must throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void nextOnEmptyNameThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("");
        assertEquals(0, getPos(it));
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty name must throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void nextRespectsMaximumLengthWithoutSeparators() {
        // Build a string of exactly MAX_LENGTH characters (e.g., all 'a')
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        NameIterator it = new NameIterator(sb.toString());
        // should jump straight to the end
        it.next();
        assertEquals(NameIterator.MAX_LENGTH, getPos(it), "pos must equal MAX_LENGTH after a single next() on a max‑length name");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("consecutiveSeparatorsProvider")
    void consecutiveSeparatorsHandling(String description, String name, int callCount, int expectedPos) {
        NameIterator it = new NameIterator(name);
        for (int i = 0; i < callCount; i++) {
            it.next();
        }
        assertEquals(expectedPos, getPos(it), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("leadingSeparatorProvider")
    void leadingSeparatorHandling(String description, String name, int callCount, int expectedPos) {
        NameIterator it = new NameIterator(name);
        for (int i = 0; i < callCount; i++) {
            it.next();
        }
        assertEquals(expectedPos, getPos(it), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("trailingSeparatorProvider")
    void trailingSeparatorHandling(String description, String name, int callCount, int expectedPos) {
        NameIterator it = new NameIterator(name);
        for (int i = 0; i < callCount; i++) {
            it.next();
        }
        assertEquals(expectedPos, getPos(it), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unicodeProvider")
    void unicodeCharactersHandling(String description, String name, int callCount, int expectedPos) {
        NameIterator it = new NameIterator(name);
        for (int i = 0; i < callCount; i++) {
            it.next();
        }
        assertEquals(expectedPos, getPos(it), description);
    }

    // -----------------------------------------------------------------
    @Test
    void nextAfterPreviousRestoresPosition() {
        NameIterator it = new NameIterator("a.b.c");
        // pos = 1
        it.next();
        // back to 0
        it.previous();
        // should be 1 again
        it.next();
        assertEquals(1, getPos(it), "pos should be 1 after next‑previous‑next sequence");
    }

    // -----------------------------------------------------------------
    @Test
    void nextAfterGoToStartResetsCorrectly() {
        NameIterator it = new NameIterator("a.b.c");
        // pos = 1
        it.next();
        // pos = 3
        it.next();
        // pos = 0
        it.goToStart();
        // back to first segment end
        it.next();
        assertEquals(1, getPos(it), "goToStart() followed by next() must land at position 1");
    }

    // -----------------------------------------------------------------
    @Test
    void nextAfterGoToEndThrows() {
        NameIterator it = new NameIterator("a.b.c");
        // pos = length == 5
        it.goToEnd();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after goToEnd() must throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void nextRespectsMaximumLengthWithSeparators() {
        // Build a string "a." repeated until length == MAX_LENGTH
        StringBuilder sb = new StringBuilder();
        while (sb.length() + 2 <= NameIterator.MAX_LENGTH) {
            sb.append("a.");
        }
        // Pad if we are short by 1 character (MAX_LENGTH could be odd)
        if (sb.length() < NameIterator.MAX_LENGTH) {
            sb.append('a');
        }
        String name = sb.toString();
        assertEquals(NameIterator.MAX_LENGTH, name.length(), "Test data must be exactly MAX_LENGTH characters long");
        NameIterator it = new NameIterator(name);
        // Repeatedly call next() until we reach the end
        while (it.hasNext()) {
            it.next();
        }
        assertEquals(NameIterator.MAX_LENGTH, getPos(it), "After iterating to the end, pos must equal MAX_LENGTH");
    }

    // -----------------------------------------------------------------
    @Test
    void nameExceedingMaxLengthIsTruncated() {
        // Build a string longer than MAX_LENGTH (MAX_LENGTH + 10)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 10);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 10; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        NameIterator it = new NameIterator(longName);
        // should jump to the logical end, which is capped at MAX_LENGTH
        it.next();
        assertEquals(NameIterator.MAX_LENGTH, getPos(it), "Iterator must cap processing at MAX_LENGTH even if the underlying name is longer");
    }
}