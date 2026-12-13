package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getAllPreviousSegments_Test {

    /**
     * Maximum allowed length for a name (as required by the tests).
     */
    public static final int MAX_LENGTH = 2048;

    /**
     * Data provider for the “No previous segment (iterator at start)” group.
     */
    private static Stream<Arguments> noPreviousSegmentProvider() {
        return Stream.of(
                // non‑empty name, iterator at start
                Arguments.of("alpha.beta", (Runnable) () -> {
                    NameIterator it = new NameIterator("alpha.beta");
                    // explicit, though default is start
                    it.goToStart();
                    assertEquals("", it.getAllPreviousSegments(),
                            "Iterator at start should have no previous segment");
                }),
                // empty name
                Arguments.of("", (Runnable) () -> {
                    NameIterator it = new NameIterator("");
                    assertEquals("", it.getAllPreviousSegments(),
                            "Empty name always yields empty previous segment");
                })
        );
    }

    /**
     * Data provider for the “Previous segment exists (mid‑string)” group.
     */
    private static Stream<Arguments> previousSegmentMidStringProvider() {
        return Stream.of(
                Arguments.of("alpha.beta.gamma", 1, "alpha"),
                Arguments.of("alpha.beta.gamma", 2, "alpha.beta")
        );
    }

    @Test
    void whenPositionIsMinusOne_thenReturnsEmptyString() {
        // default position = start (-1)
        NameIterator it = new NameIterator("foo.bar");
        assertEquals("", it.getAllPreviousSegments(),
                "At the start of the iterator the method should return an empty string");
    }

    @Test
    void afterMovingToFirstDelimiter_returnsSegmentBeforeDelimiter() {
        NameIterator it = new NameIterator("foo.bar");
        // moves to the first delimiter after "foo"
        it.next();
        assertEquals("foo", it.getAllPreviousSegments(),
                "After moving to the first delimiter the method should return the text before it");
    }

    @Test
    void whenIteratorIsAtEnd_thenReturnsWholeName() {
        // Constructor that positions the iterator at the end (pos = name.length())
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        assertEquals("alpha.beta.gamma", it.getAllPreviousSegments(),
                "When the iterator is positioned at the end the whole name should be returned");
    }

    @Test
    void emptyNameAlwaysReturnsEmptyString() {
        NameIterator it = new NameIterator("");
        assertEquals("", it.getAllPreviousSegments(),
                "An empty name should produce an empty result regardless of position");
    }

    @Test
    void usingConstructorWithExplicitPosition() {
        // Directly set the internal position to the second delimiter
        String name = "one.two.three";
        // position of second '.'
        int secondDot = name.indexOf('.', name.indexOf('.') + 1);
        NameIterator it = new NameIterator(name, secondDot);
        assertEquals("one.two", it.getAllPreviousSegments(),
                "When the iterator is constructed with an explicit delimiter position the method should return the prefix up to that delimiter");
    }

    @ParameterizedTest(name = "{index}: name=''{0}''")
    @MethodSource("noPreviousSegmentProvider")
    void noPreviousSegmentTests(String name, Runnable assertion) {
        assertion.run();
    }

    @ParameterizedTest(name = "next() called {1} time(s) on ''{0}'' => ''{2}''")
    @MethodSource("previousSegmentMidStringProvider")
    void previousSegmentMidStringTests(String name, int nextCalls, String expected) {
        NameIterator it = new NameIterator(name);
        for (int i = 0; i < nextCalls; i++) {
            it.next();
        }
        assertEquals(expected, it.getAllPreviousSegments(),
                "After " + nextCalls + " next() calls the previous segment should be '" + expected + "'");
    }

    /**
     * Test for iterator positioned at the end (full name).
     */
    @Test
    void iteratorAtEndReturnsFullName() {
        String name = "alpha.beta.gamma";
        NameIterator it = new NameIterator(name);
        it.goToEnd();
        assertEquals(name, it.getAllPreviousSegments(),
                "When positioned at the end the whole name must be returned");
    }

    /**
     * Tests for a single‑segment name (no delimiter).
     */
    @Test
    void singleSegmentName_NoDelimiter_ReturnsEmptyAtStart() {
        NameIterator it = new NameIterator("singleSegment");
        assertEquals("", it.getAllPreviousSegments(),
                "Single segment name without moving should have no previous segment");
    }

    @Test
    void singleSegmentName_NoDelimiter_ReturnsWholeAtEnd() {
        String name = "singleSegment";
        NameIterator it = new NameIterator(name);
        it.goToEnd();
        assertEquals(name, it.getAllPreviousSegments(),
                "Single segment name at end should return the whole name");
    }

    /**
     * Tests for a name that starts with a delimiter.
     */
    @Test
    void leadingDelimiter_FirstNextReturnsEmpty() {
        NameIterator it = new NameIterator(".alpha.beta");
        // moves to the empty logical segment before first dot
        it.next();
        assertEquals("", it.getAllPreviousSegments(),
                "Previous segment before first delimiter should be empty");
    }

    @Test
    void leadingDelimiter_SecondNextReturnsPrefixIncludingFirstDot() {
        NameIterator it = new NameIterator(".alpha.beta");
        // first (empty) segment
        it.next();
        // moves to "alpha"
        it.next();
        assertEquals(".alpha", it.getAllPreviousSegments(),
                "Previous segment after second next should include the leading dot and first token");
    }

    /**
     * Consecutive delimiters – empty intermediate segment.
     */
    @Test
    void consecutiveDelimiters_EmptyIntermediateSegment() {
        NameIterator it = new NameIterator("alpha..beta");
        // after first dot (position after "alpha")
        it.next();
        // skips empty segment, now at "beta"
        it.next();
        assertEquals("alpha.", it.getAllPreviousSegments(),
                "Previous segment should contain the first dot and the empty segment");
    }

    /**
     * Maximum allowed length (2048 characters) – no delimiters.
     */
    @Test
    void maxLengthName_NoDelimiter_ReturnsWholeStringAtEnd() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('x');
        }
        String maxName = sb.toString();
        NameIterator it = new NameIterator(maxName);
        it.goToEnd();
        assertEquals(maxName, it.getAllPreviousSegments(),
                "A name exactly at MAX_LENGTH should be returned whole when iterator is at end");
    }

    /**
     * Name exceeding maximum length – constructor must reject.
     */
    @Test
    void exceedingMaxLength_throwsIllegalArgumentException() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 2);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 2; i++) {
            sb.append('y');
        }
        String tooLong = sb.toString();
        assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong),
                "Creating a NameIterator with a name longer than MAX_LENGTH must throw IllegalArgumentException");
    }

    /**
     * Unicode characters – no delimiter.
     */
    @Test
    void unicodeNoDelimiter_goToEndReturnsWholeString() {
        String unicode = "αβγ";
        NameIterator it = new NameIterator(unicode);
        it.goToEnd();
        assertEquals(unicode, it.getAllPreviousSegments(),
                "Unicode name without delimiters should be returned whole at end");
    }

    /**
     * Unicode characters with delimiter.
     */
    @Test
    void unicodeWithDelimiter_afterNextReturnsPrefix() {
        String name = "αβ.γδ";
        NameIterator it = new NameIterator(name);
        // move to segment after the dot (γδ)
        it.next();
        assertEquals("αβ", it.getAllPreviousSegments(),
                "Unicode name with delimiter should return prefix before delimiter after next()");
    }

    /**
     * Null name argument – should throw NPE on construction.
     */
    @Test
    void nullName_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new NameIterator(null),
                "Passing null as name must result in NullPointerException");
    }

    /**
     * Corrupted internal cookie – position negative (e.g., -2).
     */
    @Test
    void corruptedCookie_negativePosition_throwsStringIndexOutOfBoundsException() throws Exception {
        NameIterator it = new NameIterator("alpha.beta");
        // Assume the internal cookie is stored in a private int field named "cookie"
        Field cookieField = NameIterator.class.getDeclaredField("cookie");
        cookieField.setAccessible(true);
        // force getAllPreviousSegments() to see a negative position
        cookieField.setInt(it, -2);
        assertThrows(StringIndexOutOfBoundsException.class, it::getAllPreviousSegments,
                "A negative internal position should cause StringIndexOutOfBoundsException");
    }

    /**
     * Corrupted internal cookie – position beyond name length.
     */
    @Test
    void corruptedCookie_positionBeyondLength_throwsStringIndexOutOfBoundsException() throws Exception {
        String name = "alpha.beta";
        NameIterator it = new NameIterator(name);
        Field cookieField = NameIterator.class.getDeclaredField("cookie");
        cookieField.setAccessible(true);
        // out‑of‑range positive index
        cookieField.setInt(it, name.length() + 5);
        assertThrows(StringIndexOutOfBoundsException.class, it::getAllPreviousSegments,
                "A position beyond the string length should cause StringIndexOutOfBoundsException");
    }
}