package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_hasPrevious_Test {

    private NameIterator iterator;

//     private final String name;

    /**
     *  Current position:
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.AfterEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.Arguments;
     *   -1  → before the first character,
     *    0  → on the first character,
     *    …  → on subsequent characters,
     *    length() → after the last character (end).
     */
    private int pos;

    @BeforeEach
    void setupBeforeEach() {
        // Default iterator used by several tests
        iterator = new NameIterator("foo.bar");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        iterator = null;
    }

    /**
     * Helper that forces the private {@code pos} field to a given value.
     */
    private static void setPos(NameIterator it, int value) {
        try {
            Field f = NameIterator.class.getDeclaredField("pos");
            f.setAccessible(true);
            f.setInt(it, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set pos via reflection", e);
        }
    }

    private static Stream<Arguments> positivePosProvider() {
        // case 1: default construction → pos == 0 (default int value)
        NameIterator defaultIter = new NameIterator("any");
        // case 2: manually set pos = 5
        NameIterator fiveIter = new NameIterator("any");
        setPos(fiveIter, 5);
        return Stream.of(Arguments.of(defaultIter, true, "Default constructed iterator (pos == 0)"), Arguments.of(fiveIter, true, "Pos manually set to 5"));
    }

    private static Stream<Arguments> negativePosProvider() {
        NameIterator minusOne = new NameIterator("any");
        setPos(minusOne, -1);
        NameIterator minusTwo = new NameIterator("any");
        setPos(minusTwo, -2);
        return Stream.of(Arguments.of(minusOne, false, "Pos manually set to -1 (boundary)"), Arguments.of(minusTwo, false, "Pos manually set to -2 (below boundary)"));
    }

    /**
     * Moves the iterator one character forward if possible.
     */
    public void next() {
        if (pos < name.length()) {
            pos++;
        }
    }

    /**
     * Moves the iterator one character backward if a previous element exists.
     * If the iterator is already at the start position ({@code -1}) the method does nothing
     * instead of throwing {@link java.util.NoSuchElementException}.
     */
    public void previous() {
        if (hasPrevious()) {
            pos--;
        }
    }

    /**
     * Returns {@code true} when the iterator is positioned at index {@code 0} or later.
     */
    public boolean hasPrevious() {
        return pos >= 0;
    }

    /**
     * Positions the iterator before the first character.
     */
    public void goToStart() {
        this.pos = -1;
    }

    /**
     * Positions the iterator after the last character.
     */
    public void goToEnd() {
        this.pos = name.length();
    }

    @Test
    void hasPrevious_isFalseAtStart() {
        // Ensure iterator is positioned before the first segment (pos == -1)
        iterator.goToStart();
        assertFalse(iterator.hasPrevious(), "hasPrevious() should be false before any navigation");
    }

    @Test
    void hasPrevious_isTrueAfterNext() {
        // Move forward one character
        iterator.next();
        assertTrue(iterator.hasPrevious(), "hasPrevious() should be true after moving forward");
    }

    @Test
    void hasPrevious_becomesFalseAfterReturningToStart() {
        // pos > -1
        iterator.next();
        // back to -1
        iterator.previous();
        assertFalse(iterator.hasPrevious(), "hasPrevious() should be false after returning to start");
    }

    @Test
    void hasPrevious_isTrueWhenConstructedAtEnd() {
        // Constructor that starts at the end (pos == length)
        NameIterator endIterator = new NameIterator("foo.bar", true);
        assertTrue(endIterator.hasPrevious(), "hasPrevious() should be true when iterator starts at the end");
    }

    @Test
    void hasPrevious_withEmptyName() {
        NameIterator empty = new NameIterator("");
        // Initially positioned before start
        assertFalse(empty.hasPrevious(), "Empty name: hasPrevious() should be false at the beginning");
        // Move to end explicitly
        empty.goToEnd();
        assertTrue(empty.hasPrevious(), "Empty name: hasPrevious() should be true after goToEnd()");
    }

    @Test
    void hasPrevious_afterMultipleAdvances() {
        // name with three segments
        NameIterator multi = new NameIterator("a.b.c");
        // after "a."
        multi.next();
        assertTrue(multi.hasPrevious(), "After first next, hasPrevious should be true");
        // after "b."
        multi.next();
        assertTrue(multi.hasPrevious(), "After second next, hasPrevious should still be true");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("positivePosProvider")
    void hasPrevious_positiveBranch(NameIterator it, boolean expected, String description) {
        assertEquals(expected, it.hasPrevious(), "hasPrevious() should be true when " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativePosProvider")
    void hasPrevious_negativeBranch(NameIterator it, boolean expected, String description) {
        assertEquals(expected, it.hasPrevious(), "hasPrevious() should be false when " + description);
    }

    @Test
    void hasPrevious_afterPreviousMovesToStart() {
        // Default iterator starts with pos == 0; previous() moves to -1
        iterator.previous();
        assertFalse(iterator.hasPrevious(), "After calling previous() from the start position, hasPrevious() must be false");
    }

    @Test
    void hasPrevious_afterGoToStart() {
        iterator.goToStart();
        assertFalse(iterator.hasPrevious(), "After goToStart(), hasPrevious() must be false");
    }

    @Test
    void hasPrevious_afterNextThenPreviousReturnsToZero() {
        // pos becomes 1
        iterator.next();
        // back to 0
        iterator.previous();
        assertTrue(iterator.hasPrevious(), "After next() followed by previous(), pos == 0 → hasPrevious() should be true");
    }

    /**
     * For debugging / test purposes – not used by the supplied tests.
     */
    @Override
    public String toString() {
        return "NameIterator{name='" + name + "', pos=" + pos + '}';
    }
}