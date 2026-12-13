package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class NameIterator_hasNext_Test {

    @Nested
    @DisplayName("hasNext – basic and edge scenarios")
    class BasicAndEdgeScenarios {

        static Stream<Arguments> basicCases() {
            return Stream.of(// name, initialPos, expectedResult, description
            Arguments.of("abc", 0, true, "At start of a non‑empty name, position 0 < length 3 → true"), Arguments.of("abc", 2, true, "Position 2 (second character) still leaves one character → true"), Arguments.of("abc", 3, false, "Position equals length → false"), Arguments.of("", 0, false, "Empty name, length 0, position 0 → false"), Arguments.of("a", 1, false, "Single‑character name, position at end → false"), Arguments.of("a", 0, true, "Single‑character name, start position → true"), Arguments.of("abcdefghijklmnopqrstuvwxyz", 25, true, "Second‑last character of a 26‑char name → true"), Arguments.of("abcdefghijklmnopqrstuvwxyz", 26, false, "Exactly at the end of a 26‑char name → false"));
        }

        @ParameterizedTest(name = "{index}: {3}")
        @MethodSource("basicCases")
        void testBasicScenarios(String name, int initialPos, boolean expected, String description) {
            NameIterator iterator = iteratorWithPosition(name, initialPos);
            assertEquals(expected, iterator.hasNext(), () -> "hasNext() returned unexpected result for: " + description);
        }
    }

    @Nested
    @DisplayName("hasNext – max length boundaries")
    class MaxLengthBoundaries {

        static Stream<Arguments> maxLengthCases() {
            String maxLenName = "a".repeat(NameIterator.MAX_LENGTH);
            return Stream.of(Arguments.of(maxLenName, 0, true, "Start of a MAX_LENGTH string → true"), Arguments.of(maxLenName, NameIterator.MAX_LENGTH - 1, true, "Last character of a MAX_LENGTH string → true"), Arguments.of(maxLenName, NameIterator.MAX_LENGTH, false, "Position exactly at MAX_LENGTH → false"));
        }

        @ParameterizedTest(name = "{index}: {3}")
        @MethodSource("maxLengthCases")
        void testMaxLengthBoundaries(String name, int initialPos, boolean expected, String description) {
            NameIterator iterator = iteratorWithPosition(name, initialPos);
            assertEquals(expected, iterator.hasNext(), () -> "hasNext() returned unexpected result for: " + description);
        }
    }

    @Nested
    @DisplayName("hasNext – beyond max length")
    class BeyondMaxLength {

        static Stream<Arguments> beyondMaxCases() {
            // 2050 chars
            String longerName = "a".repeat(NameIterator.MAX_LENGTH + 2);
            return Stream.of(Arguments.of(longerName, NameIterator.MAX_LENGTH, true, "Position 2048 in a 2050‑char string → true"), Arguments.of(longerName, NameIterator.MAX_LENGTH + 2, false, "Position at the very end of the 2050‑char string → false"));
        }

        @ParameterizedTest(name = "{index}: {3}")
        @MethodSource("beyondMaxCases")
        void testBeyondMaxLength(String name, int initialPos, boolean expected, String description) {
            NameIterator iterator = iteratorWithPosition(name, initialPos);
            assertEquals(expected, iterator.hasNext(), () -> "hasNext() returned unexpected result for: " + description);
        }
    }

    @Nested
    @DisplayName("hasNext – negative position (invalid but observable)")
    class NegativePosition {

        @Test
        void negativePositionReturnsTrueWhenNameNonEmpty() {
            NameIterator iterator = iteratorWithPosition("xyz", -1);
            // According to the implementation, only the < length check is performed.
            assertTrue(iterator.hasNext(), "Even with a negative position, -1 < 3 should yield true");
        }
    }

    @Nested
    @DisplayName("hasNext – Unicode surrogate pair handling")
    class UnicodeSurrogatePairs {

        static Stream<Arguments> unicodeCases() {
            // Two emoji characters: each is a surrogate pair → total char length = 4
            String emoji = "\uD83D\uDE00\uD83D\uDE01";
            return Stream.of(Arguments.of(emoji, 0, true, "Start of surrogate‑pair string (length 4) → true"), Arguments.of(emoji, 4, false, "Position equals total char length (4) → false"));
        }

        @ParameterizedTest(name = "{index}: {3}")
        @MethodSource("unicodeCases")
        void testUnicodeSurrogatePairs(String name, int initialPos, boolean expected, String description) {
            NameIterator iterator = iteratorWithPosition(name, initialPos);
            assertEquals(expected, iterator.hasNext(), () -> "hasNext() returned unexpected result for: " + description);
        }
    }

    @Nested
    @DisplayName("hasNext – exception scenarios")
    class ExceptionScenarios {

        @Test
        void nullNameThrowsNPE() {
            // Create a normal iterator then force its name to null
            NameIterator iterator = iteratorWithPosition("dummy", 0);
            setNameToNull(iterator);
            assertThrows(NullPointerException.class, iterator::hasNext, "Calling hasNext() with a null underlying name must throw NPE");
        }

        @Test
        void nullNameWithNegativePosThrowsNPE() {
            NameIterator iterator = iteratorWithPosition("dummy", -1);
            setNameToNull(iterator);
            assertThrows(NullPointerException.class, iterator::hasNext, "Even with a negative position, a null name should cause NPE");
        }

        @Test
        void nullNameAtMaxLengthPosThrowsNPE() {
            NameIterator iterator = iteratorWithPosition("dummy", NameIterator.MAX_LENGTH);
            setNameToNull(iterator);
            assertThrows(NullPointerException.class, iterator::hasNext, "Null name should cause NPE regardless of the position value");
        }
    }

    /**
     * Creates a {@link NameIterator} with the supplied {@code name} and then forces
     * its internal {@code pos} field to {@code position} using reflection.
     *
     * @param name     the name string (may be {@code null} – callers may set it later)
     * @param position the desired iterator position
     * @return a ready‑to‑use {@link NameIterator}
     */
    private static NameIterator iteratorWithPosition(String name, int position) {
        // Use the public constructor that accepts a String; it does not validate the position.
        NameIterator iterator = new NameIterator(name == null ? "" : name);
        try {
            Field posField = NameIterator.class.getDeclaredField("pos");
            posField.setAccessible(true);
            posField.setInt(iterator, position);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set iterator position via reflection", e);
        }
        return iterator;
    }

    /**
     * Sets the private {@code name} field of the iterator to {@code null}.
     *
     * @param iterator the iterator whose name should become {@code null}
     */
    private static void setNameToNull(NameIterator iterator) {
        try {
            Field nameField = NameIterator.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(iterator, null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set iterator name to null via reflection", e);
        }
    }

    @Test
    void hasNextInitiallyTrueForNonEmptyName() {
        NameIterator iterator = new NameIterator("foo.bar");
        assertTrue(iterator.hasNext(), "hasNext() should be true when the iterator is positioned before the first segment");
    }

    @Test
    void hasNextInitiallyFalseWhenStartedAtEnd() {
        NameIterator iterator = new NameIterator("foo.bar", true);
        assertFalse(iterator.hasNext(), "hasNext() should be false when the iterator is constructed to start at the end");
    }

    @Test
    void hasNextBecomesFalseAfterIteratingAllSegments() {
        NameIterator iterator = new NameIterator("one.two.three");
        // iterate through all three segments
        // moves to after "one"
        iterator.next();
        // moves to after "two"
        iterator.next();
        // moves to after "three"
        iterator.next();
        assertFalse(iterator.hasNext(), "hasNext() should be false after the iterator has moved past the last segment");
    }

    @Test
    void hasNextAfterCallingGoToEndIsFalse() {
        NameIterator iterator = new NameIterator("single");
        // positions at the end of the name
        iterator.goToEnd();
        assertFalse(iterator.hasNext(), "hasNext() should be false after goToEnd() positions the iterator at the end");
    }

    @Test
    void hasNextWithSingleSegmentBeforeAndAfterNext() {
        NameIterator iterator = new NameIterator("segment");
        // Before any call to next()
        assertTrue(iterator.hasNext(), "Initially hasNext() must be true for a non‑empty name");
        // Move to the end of the only segment
        iterator.next();
        // After moving past the only segment the iterator should be at the end
        assertFalse(iterator.hasNext(), "After consuming the only segment, hasNext() must be false");
    }
}
