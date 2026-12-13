package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

class NameIterator_goToEnd_Test {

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

    @Test
    void goToEndFromStart() {
        String name = "alpha.beta.gamma";
        NameIterator iterator = new NameIterator(name);
        // initially positioned before the first segment
        assertEquals(-1, iterator.getPosition(), "Initial position should be -1");
        // move to the end
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position should be at the end of the name");
        assertFalse(iterator.hasNext(), "There should be no next segment after goToEnd");
    }

    @Test
    void goToEndFromMiddle() {
        String name = "one.two.three";
        NameIterator iterator = new NameIterator(name);
        // advance to the second segment
        // now at "one"
        iterator.next();
        // now at "two"
        iterator.next();
        assertEquals("two", iterator.getPreviousSegment(), "Previous segment should be 'two'");
        // go to the end from the middle
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position should be at the end of the name");
        assertFalse(iterator.hasNext(), "hasNext must be false after goToEnd");
    }

    @Test
    void goToEndWhenAlreadyAtEnd() {
        String name = "single";
        // Constructor (String, boolean) – second argument true starts iterator at the end
        NameIterator iterator = new NameIterator(name, true);
        assertEquals(name.length(), iterator.getPosition(), "Initial position should already be at the end");
        // should be idempotent
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position should remain at the end after repeated goToEnd()");
        assertFalse(iterator.hasNext(), "hasNext() must stay false");
    }

    @Test
    void goToEndWithEmptyName() {
        String name = "";
        NameIterator iterator = new NameIterator(name);
        // empty name means length 0; position starts at -1
        assertEquals(-1, iterator.getPosition(), "Empty name starts at position -1");
        iterator.goToEnd();
        assertEquals(0, iterator.getPosition(), "After goToEnd, position should be 0 (the length of the empty string)");
        assertFalse(iterator.hasNext(), "hasNext must be false for empty name");
    }

    /* -------------------------------------------------
     *  Parameterised tests for the basic “goToEnd method behavior”
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name=''{0}''")
    @MethodSource("basicNamesProvider")
    void goToEnd_basicBehavior(String name) {
        // Arrange
        NameIterator iterator = new NameIterator(name);
        // Act
        iterator.goToEnd();
        // Assert position is exactly the string length (covers empty, normal and long strings)
        assertEquals(name.length(), iterator.getPosition(), "Position after goToEnd() must be the length of the name");
        // No further element must be available
        assertFalse(iterator.hasNext(), "hasNext() must be false after reaching the end");
        // Calling next() after the end must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() at the end should throw NoSuchElementException");
    }

    /* -------------------------------------------------
     *  goToEnd after an intermediate manual position (pre.suffix example)
     * ------------------------------------------------- */
    @Test
    void goToEndFromIntermediatePosition() {
        String name = "pre.suffix";
        NameIterator iterator = new NameIterator(name);
        // Simulate having moved two segments forward (position 2)
        setPosition(iterator, 2);
        assertEquals(2, iterator.getPosition(), "Pre‑condition: position should be 2");
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "After goToEnd() the cursor must jump to the absolute end");
        assertFalse(iterator.hasNext(), "hasNext() must be false after goToEnd()");
        // The previous segment should be the last token ("suffix")
        assertEquals("suffix", iterator.getPreviousSegment(), "Previous segment after goToEnd() must be the last token");
    }

    /* -------------------------------------------------
     *  goToEnd from the start position – verify previous segment
     * ------------------------------------------------- */
    @Test
    void goToEndFromStartPosition() {
        String name = "segment1.segment2.segment3";
        NameIterator iterator = new NameIterator(name);
        // Position is initially -1 (before first segment)
        assertEquals(-1, iterator.getPosition(), "Initial position should be -1");
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position after goToEnd() must be the full length");
        assertFalse(iterator.hasNext(), "hasNext() must be false at the end");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true after reaching the end");
        assertEquals("segment3", iterator.getPreviousSegment(), "Previous segment must be the last token");
    }

    /* -------------------------------------------------
     *  Consecutive delimiters – empty segments handling
     * ------------------------------------------------- */
    @Test
    void goToEndWithConsecutiveDelimiters() {
        String name = "a..b...c";
        NameIterator iterator = new NameIterator(name);
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position must be the full length even with empty segments");
        assertFalse(iterator.hasNext(), "hasNext() must be false at the end");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true");
        assertEquals("c", iterator.getPreviousSegment(), "The last non‑empty token should be returned as previous segment");
    }

    /* -------------------------------------------------
     *  Unicode characters – ensure correct length handling
     * ------------------------------------------------- */
    @Test
    void goToEndWithUnicodeCharacters() {
        String name = "αβγ.δεζ";
        NameIterator iterator = new NameIterator(name);
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position must equal the Unicode string length");
        assertFalse(iterator.hasNext(), "hasNext() must be false");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true");
        assertEquals("δεζ", iterator.getPreviousSegment(), "Unicode token after the dot must be returned as previous segment");
    }

    /* -------------------------------------------------
     *  Trailing delimiter – final empty segment
     * ------------------------------------------------- */
    @Test
    void goToEndWithTrailingDelimiter() {
        String name = "foo.";
        NameIterator iterator = new NameIterator(name);
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position must be the full length");
        assertFalse(iterator.hasNext(), "hasNext() must be false");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true");
        assertEquals("", iterator.getPreviousSegment(), "Previous segment after a trailing delimiter must be the empty string");
    }

    /* -------------------------------------------------
     *  Leading delimiter – initial empty segment
     * ------------------------------------------------- */
    @Test
    void goToEndWithLeadingDelimiter() {
        String name = ".bar";
        NameIterator iterator = new NameIterator(name);
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "Position must be the full length");
        assertFalse(iterator.hasNext(), "hasNext() must be false");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true");
        assertEquals("bar", iterator.getPreviousSegment(), "Previous segment must be the last token after the leading delimiter");
    }

    /* -------------------------------------------------
     *  goToEnd after manual navigation to an intermediate offset
     * ------------------------------------------------- */
    @Test
    void goToEndAfterIntermediateNavigation() {
        String name = "one.two.three.four";
        NameIterator iterator = new NameIterator(name);
        // Manually set the cursor after the first segment ("one.") → position 4 (or 5 depending on implementation)
        // The test data suggests position 5, so we set that explicitly.
        setPosition(iterator, 5);
        assertEquals(5, iterator.getPosition(), "Pre‑condition: position should be 5");
        iterator.goToEnd();
        assertEquals(name.length(), iterator.getPosition(), "After goToEnd() the cursor must be at the absolute end");
        assertFalse(iterator.hasNext(), "hasNext() must be false");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true");
        assertEquals("four", iterator.getPreviousSegment(), "Previous segment after goToEnd() must be the final token");
    }

    /* -------------------------------------------------
     *  Null name – expect NullPointerException when goToEnd() is invoked
     * ------------------------------------------------- */
    @Test
    void goToEndWithNullName() {
        // The constructor itself will throw NPE when we later call goToEnd()
        NameIterator iterator = new NameIterator(null);
        assertThrows(NullPointerException.class, iterator::goToEnd, "Calling goToEnd() on a NameIterator created with null should throw NullPointerException");
    }
}
