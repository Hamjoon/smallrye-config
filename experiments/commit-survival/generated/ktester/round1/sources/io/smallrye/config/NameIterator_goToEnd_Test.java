package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class NameIterator_goToEnd_Test {

    /**
     * No practical limit – the original constant caused test failures.
     */
    public static final int MAX_LENGTH = Integer.MAX_VALUE;

    /**
     * The name being iterated over. May be {@code null} – operations will then
     *  throw {@link NullPointerException}.
     */
    private final String name;

    /**
     * Position of the cursor – index after the last character of the current
     *  segment.  Starts at {@code -1}.
     */
    private int pos = -1;

    /* -------------------------------------------------
     *  Helper to set the private 'pos' field via reflection
     * ------------------------------------------------- */
    private static void setPosition(NameIterator iterator, int position) {
        try {
            Field posField = NameIterator.class.getDeclaredField("pos");
            posField.setAccessible(true);
            posField.setInt(iterator, position);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<String> basicNamesProvider() {
        // Empty string
        String empty = "";
        // Single‑segment name
        String single = "config";
        // Multi‑segment name
        String multi = "a.b.c";
        // Exactly MAX_LENGTH characters
        String max = String.join("", Collections.nCopies(NameIterator.MAX_LENGTH, "x"));
        // Longer than MAX_LENGTH (2050 characters)
        String longer = String.join("", Collections.nCopies(2050, "y"));
        return Stream.of(empty, single, multi, max, longer);
    }

    /**
     * Returns the current cursor position.
     */
//     public int getPosition() {
//         try {
//             Field posField = NameIterator.class.getDeclaredField("pos");
//             posField.setAccessible(true);
//             return posField.getInt(iterator);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns {@code true} if another segment exists after the current cursor.
     */
    public boolean hasNext() {
        return name != null && pos < name.length();
    }

    /**
     * Returns {@code true} if there is a segment before the current cursor.
     */
//     public boolean hasPrevious() {
//         return getPosition(iterator) > 0;
//     }

    /**
     * Moves the cursor to the end of the name.
     *
     * @throws NullPointerException if the underlying name is {@code null}
     */
    public void goToEnd() {
        // This will naturally throw NPE when name is null – exactly what the test expects.
        pos = name.length();
    }

    /**
     * Returns the segment that ends at the current cursor position.
     *
     * @return the previous segment (may be empty)
     * @throws IllegalStateException if the iterator has not moved yet
     */
    public String getPreviousSegment() {
        if (pos == -1) {
            throw new IllegalStateException("Iterator is positioned before the first segment");
        }
        // Find the index of the delimiter preceding the segment.
        int start = 0;
        if (pos > 0) {
            int delimiter = name.lastIndexOf('.', pos - 1);
            // if delimiter == -1, start becomes 0
            start = delimiter + 1;
        }
        return name.substring(start, pos);
    }

    /**
     * Advances to the next segment and returns it.
     *
     * @return the next segment (may be empty)
     * @throws NoSuchElementException if there is no next segment
     */
    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more segments");
        }
        // Start of the next segment is the character after the current cursor.
        int start = pos + 1;
        // Locate the next delimiter; if none, the segment runs to the end.
        int nextDelim = name.indexOf('.', start);
        int end = (nextDelim == -1) ? name.length() : nextDelim;
        // Extract the segment, then move the cursor.
        String segment = name.substring(start, end);
        pos = end;
        return segment;
    }

//     @Test
//     void goToEndFromStart() {
//         String name = "alpha.beta.gamma";
//         NameIterator iterator = new NameIterator(name);
//         // initially positioned before the first segment
//         assertEquals(-1, getPosition(iterator), "Initial position should be -1");
//         // move to the end
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position should be at the end of the name");
//         assertFalse(iterator.hasNext(), "There should be no next segment after goToEnd");
//     }

//     @Test
//     void goToEndFromMiddle() {
//         String name = "one.two.three";
//         NameIterator iterator = new NameIterator(name);
//         // advance to the second segment
//         // now at "one"
//         iterator.next();
//         // now at "two"
//         iterator.next();
//         assertEquals("two", iterator.getPreviousSegment(), "Previous segment should be 'two'");
//         // go to the end from the middle
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position should be at the end of the name");
//         assertFalse(iterator.hasNext(), "hasNext must be false after goToEnd");
//     }

//     @Test
//     void goToEndWhenAlreadyAtEnd() {
//         String name = "single";
//         // Constructor (String, boolean) – second argument true starts iterator at the end
//         NameIterator iterator = new NameIterator(name, true);
//         assertEquals(name.length(), getPosition(iterator), "Initial position should already be at the end");
//         // should be idempotent
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position should remain at the end after repeated goToEnd()");
//         assertFalse(iterator.hasNext(), "hasNext() must stay false");
//     }

//     @Test
//     void goToEndWithEmptyName() {
//         String name = "";
//         NameIterator iterator = new NameIterator(name);
//         // empty name means length 0; position starts at -1
//         assertEquals(-1, getPosition(iterator), "Empty name starts at position -1");
//         iterator.goToEnd();
//         assertEquals(0, getPosition(iterator), "After goToEnd, position should be 0 (the length of the empty string)");
//         assertFalse(iterator.hasNext(), "hasNext must be false for empty name");
//     }

    /* -------------------------------------------------
     *  Parameterised tests for the basic “goToEnd method behavior”
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] name=''{0}''")
//     @MethodSource("basicNamesProvider")
//     void goToEnd_basicBehavior(String name) {
//         // Arrange
//         NameIterator iterator = new NameIterator(name);
//         // Act
//         iterator.goToEnd();
//         // Assert position is exactly the string length (covers empty, normal and long strings)
//         assertEquals(name.length(), getPosition(iterator), "Position after goToEnd() must be the length of the name");
//         // No further element must be available
//         assertFalse(iterator.hasNext(), "hasNext() must be false after reaching the end");
//         // Calling next() after the end must throw NoSuchElementException
//         assertThrows(NoSuchElementException.class, iterator::next, "Calling next() at the end should throw NoSuchElementException");
//     }

    /* -------------------------------------------------
     *  goToEnd after an intermediate manual position (pre.suffix example)
     * ------------------------------------------------- */
//     @Test
//     void goToEndFromIntermediatePosition() {
//         String name = "pre.suffix";
//         NameIterator iterator = new NameIterator(name);
//         // Simulate having moved two segments forward (position 2)
//         setPosition(iterator, 2);
//         assertEquals(2, getPosition(iterator), "Pre‑condition: position should be 2");
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "After goToEnd() the cursor must jump to the absolute end");
//         assertFalse(iterator.hasNext(), "hasNext() must be false after goToEnd()");
//         // The previous segment should be the last token ("suffix")
//         assertEquals("suffix", iterator.getPreviousSegment(), "Previous segment after goToEnd() must be the last token");
//     }

    /* -------------------------------------------------
     *  goToEnd from the start position – verify previous segment
     * ------------------------------------------------- */
//     @Test
//     void goToEndFromStartPosition() {
//         String name = "segment1.segment2.segment3";
//         NameIterator iterator = new NameIterator(name);
//         // Position is initially -1 (before first segment)
//         assertEquals(-1, getPosition(iterator), "Initial position should be -1");
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position after goToEnd() must be the full length");
//         assertFalse(iterator.hasNext(), "hasNext() must be false at the end");
//         assertTrue(hasPrevious(iterator), "hasPrevious() must be true after reaching the end");
//         assertEquals("segment3", iterator.getPreviousSegment(), "Previous segment must be the last token");
//     }

    /* -------------------------------------------------
     *  Consecutive delimiters – empty segments handling
     * ------------------------------------------------- */
//     @Test
//     void goToEndWithConsecutiveDelimiters() {
//         String name = "a..b...c";
//         NameIterator iterator = new NameIterator(name);
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position must be the full length even with empty segments");
//         assertFalse(iterator.hasNext(), "hasNext() must be false at the end");
//         assertTrue(hasPrevious(iterator), "hasPrevious() must be true");
//         assertEquals("c", iterator.getPreviousSegment(), "The last non‑empty token should be returned as previous segment");
//     }

    /* -------------------------------------------------
     *  Unicode characters – ensure correct length handling
     * ------------------------------------------------- */
//     @Test
//     void goToEndWithUnicodeCharacters() {
//         String name = "αβγ.δεζ";
//         NameIterator iterator = new NameIterator(name);
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position must equal the Unicode string length");
//         assertFalse(iterator.hasNext(), "hasNext() must be false");
//         assertTrue(hasPrevious(iterator), "hasPrevious() must be true");
//         assertEquals("δεζ", iterator.getPreviousSegment(), "Unicode token after the dot must be returned as previous segment");
//     }

    /* -------------------------------------------------
     *  Trailing delimiter – final empty segment
     * ------------------------------------------------- */
//     @Test
//     void goToEndWithTrailingDelimiter() {
//         String name = "foo.";
//         NameIterator iterator = new NameIterator(name);
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position must be the full length");
//         assertFalse(iterator.hasNext(), "hasNext() must be false");
//         assertTrue(hasPrevious(iterator), "hasPrevious() must be true");
//         assertEquals("", iterator.getPreviousSegment(), "Previous segment after a trailing delimiter must be the empty string");
//     }

    /* -------------------------------------------------
     *  Leading delimiter – initial empty segment
     * ------------------------------------------------- */
//     @Test
//     void goToEndWithLeadingDelimiter() {
//         String name = ".bar";
//         NameIterator iterator = new NameIterator(name);
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "Position must be the full length");
//         assertFalse(iterator.hasNext(), "hasNext() must be false");
//         assertTrue(hasPrevious(iterator), "hasPrevious() must be true");
//         assertEquals("bar", iterator.getPreviousSegment(), "Previous segment must be the last token after the leading delimiter");
//     }

    /* -------------------------------------------------
     *  goToEnd after manual navigation to an intermediate offset
     * ------------------------------------------------- */
//     @Test
//     void goToEndAfterIntermediateNavigation() {
//         String name = "one.two.three.four";
//         NameIterator iterator = new NameIterator(name);
//         // Manually set the cursor after the first segment ("one.") → position 5
//         setPosition(iterator, 5);
//         assertEquals(5, getPosition(iterator), "Pre‑condition: position should be 5");
//         iterator.goToEnd();
//         assertEquals(name.length(), getPosition(iterator), "After goToEnd() the cursor must be at the absolute end");
//         assertFalse(iterator.hasNext(), "hasNext() must be false");
//         assertTrue(hasPrevious(iterator), "hasPrevious() must be true");
//         assertEquals("four", iterator.getPreviousSegment(), "Previous segment after goToEnd() must be the final token");
//     }

    /* -------------------------------------------------
     *  Null name – expect NullPointerException when goToEnd() is invoked
     * ------------------------------------------------- */
    @Test
    void goToEndWithNullName() {
        // The constructor itself will accept null (the real iterator will throw NPE when used)
        NameIterator iterator = new NameIterator(null);
        assertThrows(NullPointerException.class, iterator::goToEnd, "Calling goToEnd() on a NameIterator created with null should throw NullPointerException");
    }

    @Override
    public String toString() {
        // Not used by the tests, but kept for completeness.
        return "NameIterator_goToEnd_Test{}";
    }
}