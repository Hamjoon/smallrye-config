package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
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

    private static Stream<Arguments> provideBasicGoToEndCases() {
        return Stream.of(
                // empty name
                Arguments.of("", 0, false, false),
                // single character
                Arguments.of("a", 1, false, true),
                // typical fully‑qualified class name
                Arguments.of("io.smallrye.config.NameIterator", 34, false, true),
                // name exactly MAX_LENGTH characters
                Arguments.of("x".repeat(NameIterator.MAX_LENGTH), NameIterator.MAX_LENGTH, false, true),
                // name longer than MAX_LENGTH – goToEnd() does not validate length
                Arguments.of("y".repeat(3000), 3000, false, true)
        );
    }

    @Test
    void goToEndMovesPositionToNameLength() {
        NameIterator iterator = new NameIterator(SAMPLE_NAME);
        // Initially the iterator starts before the first segment (pos = -1)
        assertEquals(-1, iterator.getPosition(), "Initial position should be -1");
        iterator.goToEnd();
        assertEquals(SAMPLE_NAME.length(), iterator.getPosition(),
                "After goToEnd() the position must equal the name length");
    }

    @Test
    void goToEndWhenAlreadyAtEndDoesNotChangePosition() {
        NameIterator iterator = new NameIterator(SAMPLE_NAME, true);
        assertEquals(SAMPLE_NAME.length(), iterator.getPosition(),
                "Constructor with startAtEnd=true should place iterator at the end");
        iterator.goToEnd();
        assertEquals(SAMPLE_NAME.length(), iterator.getPosition(),
                "Calling goToEnd() on an iterator already at the end must keep the same position");
    }

    @Test
    void goToEndWithEmptyName() {
        NameIterator iterator = new NameIterator("");
        assertEquals(-1, iterator.getPosition(), "Empty name starts at -1");
        iterator.goToEnd();
        assertEquals(0, iterator.getPosition(),
                "After goToEnd() the position of an empty name must be 0");
    }

    @Test
    void getNextSegmentAfterGoToEndReturnsNull() {
        NameIterator iterator = new NameIterator(SAMPLE_NAME);
        iterator.goToEnd();
        assertNull(iterator.getNextSegment(),
                "When the iterator is at the end, getNextSegment() should return null");
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\" → pos={1}, hasNext={2}, hasPrev={3}")
    @MethodSource("provideBasicGoToEndCases")
    void goToEndBasicBehaviour(String name, int expectedPos, boolean expectedHasNext, boolean expectedHasPrev) {
        NameIterator iterator = new NameIterator(name);
        // sanity: iterator starts before the first segment (position = -1)
        assertEquals(-1, iterator.getPosition(),
                "Initial position must be -1 before any navigation");
        iterator.goToEnd();
        assertEquals(expectedPos, iterator.getPosition(),
                "goToEnd() must set position to the name length");
        assertEquals(expectedHasNext, iterator.hasNext(),
                "hasNext() after goToEnd() must match expectation");
        assertEquals(expectedHasPrev, iterator.hasPrevious(),
                "hasPrevious() after goToEnd() must match expectation");
    }

    @Test
    void goToEndAfterNextResetsToEnd() {
        NameIterator iterator = new NameIterator("segment.one.two");
        // move to first segment ("segment")
        iterator.next();
        iterator.goToEnd();
        assertEquals("segment.one.two".length(), iterator.getPosition(),
                "goToEnd() must ignore current cursor and move to the absolute end");
        assertFalse(iterator.hasNext(), "No next segment should be available at the end");
        assertTrue(iterator.hasPrevious(), "Previous segment should be available after goToEnd()");
    }

    @Test
    void goToEndAfterPreviousResetsToEnd() {
        NameIterator iterator = new NameIterator("segment.one.two");
        // Move to the last segment first, then step back once
        iterator.goToEnd();
        // now positioned at the start of "two"
        iterator.previous();
        iterator.goToEnd();
        assertEquals("segment.one.two".length(), iterator.getPosition(),
                "goToEnd() must place the cursor at the string end regardless of prior backward movement");
        assertFalse(iterator.hasNext());
        assertTrue(iterator.hasPrevious());
    }

    @Test
    void goToEndAfterTwoNextCalls() {
        NameIterator iterator = new NameIterator("segment.one.two");
        // "segment"
        iterator.next();
        // "one"
        iterator.next();
        iterator.goToEnd();
        assertEquals("segment.one.two".length(), iterator.getPosition(),
                "goToEnd() must reset to the full length after several next() calls");
        assertFalse(iterator.hasNext());
        assertTrue(iterator.hasPrevious());
    }

    @Test
    void goToEndAfterGoToStart() {
        NameIterator iterator = new NameIterator("a.b.c");
        // position = -1
        iterator.goToStart();
        iterator.goToEnd();
        assertEquals(5, iterator.getPosition(),
                "goToEnd() after goToStart() must move cursor to the end (length 5)");
        assertFalse(iterator.hasNext());
        assertTrue(iterator.hasPrevious());
    }

    @Test
    void goToEndWithTrailingDelimiter() {
        NameIterator iterator = new NameIterator("a.");
        iterator.goToEnd();
        assertEquals(2, iterator.getPosition(),
                "Trailing delimiter must be counted in the length");
        assertFalse(iterator.hasNext());
        assertTrue(iterator.hasPrevious());
    }

    @Test
    void goToEndWithUnicodeEmoji() {
        // The string consists of a single emoji (U+1F600) represented by a surrogate pair.
        String emoji = "\uD83D\uDE00";
        assertEquals(2, emoji.length(), "Emoji should be two UTF‑16 code units");
        NameIterator iterator = new NameIterator(emoji);
        iterator.goToEnd();
        assertEquals(2, iterator.getPosition(),
                "Position must equal the UTF‑16 length of the string");
        assertFalse(iterator.hasNext());
        assertTrue(iterator.hasPrevious());
    }

    @Test
    void nextAfterGoToEndThrows() {
        NameIterator iterator = new NameIterator("segment");
        iterator.goToEnd();
        assertThrows(NoSuchElementException.class, iterator::next,
                "Calling next() when the iterator is already at the end must throw NoSuchElementException");
    }

    @Test
    void previousAfterGoToEndNavigatesBackCorrectly() {
        NameIterator iterator = new NameIterator("segment");
        iterator.goToEnd();
        // Move back to the only segment
        iterator.previous();
        assertEquals(0, iterator.getPreviousStart(),
                "Previous start should be at the beginning of the segment");
        assertEquals("segment", iterator.getPreviousSegment(),
                "getPreviousSegment() must return the whole segment after moving back");
        assertFalse(iterator.hasPrevious(),
                "After moving to the first segment, there must be no further previous segment");
    }

    @Test
    void goToEndDoesNotAlterOriginalName() {
        String original = "immutable";
        NameIterator iterator = new NameIterator(original);
        iterator.goToEnd();
        assertEquals(original, iterator.getName(),
                "The underlying name must remain unchanged after goToEnd()");
    }

    @Test
    void goToEndWithNullNameThrowsNPE() {
        NameIterator iterator = new NameIterator(null);
        assertThrows(NullPointerException.class, iterator::goToEnd,
                "Calling goToEnd() on an iterator constructed with a null name must throw NullPointerException");
    }
}