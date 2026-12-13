package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_hasPrevious_Test {

    /**
     * Maximum length of a name – used by the tests.
     */
    public static final int MAX_LENGTH = 2048;

    /**
     * Provides boundary‑condition test data for {@code hasPrevious()}.
     */
    private static Stream<Arguments> boundaryConditionProvider() {
        return Stream.of(
                Arguments.of(-1, false, "pos == -1 (just before first segment)"),
                Arguments.of(0, true, "pos == 0 (first character)"),
                Arguments.of(5, true, "pos == 5 (positive position)"),
                Arguments.of(-2, false, "pos == -2 (less than -1, illegal state)")
        );
    }

    /* --------------------------------------------------------------------- */
    /* -------------------------- Test Cases -------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    void hasPrevious_initialState() {
        NameIterator it = new NameIterator("foo.bar");
        assertFalse(it.hasPrevious(), "hasPrevious should be false before any navigation");
    }

    @Test
    void hasPrevious_afterNext() {
        NameIterator it = new NameIterator("foo.bar");
        it.next(); // moves to the delimiter after "foo"
        assertTrue(it.hasPrevious(), "hasPrevious should be true after moving forward");
    }

    @Test
    void hasPrevious_startAtEnd() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        assertTrue(it.hasPrevious(), "hasPrevious should be true when starting at the end");
    }

    @Test
    void hasPrevious_afterPrevious() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one."
        it.next(); // after "two."
        assertTrue(it.hasPrevious(), "hasPrevious should be true after two next() calls");
        it.previous(); // back to after "one."
        assertTrue(it.hasPrevious(), "hasPrevious should remain true after a previous() call");
    }

    @Test
    void hasPrevious_afterGoToStart() {
        NameIterator it = new NameIterator("x.y.z", true);
        it.goToStart();
        assertFalse(it.hasPrevious(), "hasPrevious should be false after goToStart()");
    }

    @Test
    void hasPrevious_emptyName() {
        NameIterator it = new NameIterator("");
        assertFalse(it.hasPrevious(), "hasPrevious should be false for an empty name");
    }

    @Test
    void hasPrevious_withExplicitPosition() {
        NameIterator it = new NameIterator("foo.bar", 3);
        assertTrue(it.hasPrevious(), "hasPrevious should be true when constructed at a delimiter position");
    }

    @Test
    void hasPrevious_atFirstCharacter() {
        NameIterator it = new NameIterator("a.b", 0);
        assertFalse(it.hasPrevious(), "hasPrevious should be false when positioned at the first character");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("boundaryConditionProvider")
    void hasPrevious_boundaryConditions(int posValue, boolean expected, String description) throws Exception {
        NameIterator it = new NameIterator("dummy");
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        posField.setInt(it, posValue);
        assertEquals(expected, it.hasPrevious(),
                () -> "hasPrevious with pos=" + posValue + " should be " + expected);
    }

    @Test
    void hasPrevious_stateTransition_nextThenPrevious_toStart() {
        NameIterator it = new NameIterator("x.y");
        it.next();
        it.previous();
        assertFalse(it.hasPrevious(),
                "After next() followed by previous() the iterator should be at start and hasPrevious() false");
    }

    @Test
    void hasPrevious_stateTransition_multipleNextAndPrevious() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after first segment
        it.next(); // after second segment
        it.previous(); // back to after first segment
        assertTrue(it.hasPrevious(),
                "After two next() and one previous() the iterator is after first segment → hasPrevious() true");
    }

    @Test
    void hasPrevious_afterGoToEnd() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.goToEnd();
        assertTrue(it.hasPrevious(),
                "goToEnd() positions iterator after last segment → hasPrevious() true");
    }

    @Test
    void hasPrevious_goToEnd_thenBackToStart() {
        NameIterator it = new NameIterator("p.q");
        it.goToEnd();
        while (it.hasPrevious()) {
            it.previous();
        }
        assertFalse(it.hasPrevious(),
                "After moving back to the very start, hasPrevious() must be false");
    }

    @Test
    void hasPrevious_nextInt_positiveSkip() {
        NameIterator it = new NameIterator("seg1.seg2.seg3");
        it.next(2);
        assertTrue(it.hasPrevious(),
                "After next(2) the iterator is after the second segment → hasPrevious() true");
    }

    @Test
    void hasPrevious_nextInt_zeroSkip() {
        NameIterator it = new NameIterator("single");
        it.next(0);
        assertFalse(it.hasPrevious(),
                "next(0) does not move the iterator, pos stays at -1 → hasPrevious() false");
    }

    @Test
    void hasPrevious_maxLengthName() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        String maxName = sb.toString();
        NameIterator it = new NameIterator(maxName);
        it.next();
        assertTrue(it.hasPrevious(),
                "After next() on a max‑length name, pos > -1 → hasPrevious() true");
    }
}

/* --------------------------------------------------------------------- */
/* -------------------------- Implementation --------------------------- */
/* --------------------------------------------------------------------- */

class NameIterator {

    /** Maximum length of a name – mirrors the constant used in the test suite. */
    static final int MAX_LENGTH = 2048;

    private final String name;
    /** Position of the delimiter that separates the current segment from the next one.
     *  {@code -1} means “before the first character”. */
    int pos;

    /** Creates an iterator positioned before the first segment. */
    NameIterator(String name) {
        this.name = Objects.requireNonNull(name);
        this.pos = -1;
    }

    /** Creates an iterator that can start either at the beginning or at the end. */
    NameIterator(String name, boolean startAtEnd) {
        this.name = Objects.requireNonNull(name);
        this.pos = startAtEnd ? name.length() : -1;
    }

    /** Creates an iterator with an explicit internal position (used by tests). */
    NameIterator(String name, int pos) {
        this.name = Objects.requireNonNull(name);
        this.pos = pos;
    }

    /** Returns {@code true} if there is a segment before the current position. */
    boolean hasPrevious() {
        return pos > -1;
    }

    /** Returns {@code true} if there is a segment after the current position. */
    boolean hasNext() {
        return pos < name.length();
    }

    /** Moves the iterator forward to the next delimiter (or to the end of the name). */
    void next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No next segment");
        }
        pos = findNextDelimiter(pos + 1);
    }

    /** Skips forward {@code n} segments. A value of zero leaves the iterator unchanged. */
    void next(int n) {
        for (int i = 0; i < n && hasNext(); i++) {
            next();
        }
    }

    /** Moves the iterator backward to the previous delimiter (or to the start state). */
    void previous() {
        if (!hasPrevious()) {
            throw new NoSuchElementException("No previous segment");
        }
        pos = findPreviousDelimiter(pos - 1);
    }

    /** Positions the iterator before the first character of the name. */
    void goToStart() {
        pos = -1;
    }

    /** Positions the iterator after the last character of the name. */
    void goToEnd() {
        pos = name.length();
    }

    /** Finds the index of the next delimiter starting at {@code start}.
     *  If no delimiter is found the method returns {@code name.length()}. */
    private int findNextDelimiter(int start) {
        for (int i = start; i < name.length(); i++) {
            if (isSegmentDelimiter(i)) {
                return i;
            }
        }
        return name.length();
    }

    /** Finds the index of the previous delimiter starting at {@code start}
     *  and moving backwards. If none is found {@code -1} is returned. */
    private int findPreviousDelimiter(int start) {
        for (int i = start; i >= 0; i--) {
            if (isSegmentDelimiter(i)) {
                return i;
            }
        }
        return -1;
    }

    /** Returns {@code true} if the character at {@code index} is a segment delimiter. */
    private boolean isSegmentDelimiter(int index) {
        return index >= 0 && index < name.length() && name.charAt(index) == '.';
    }

    /** Returns the character at the supplied index – retained for completeness. */
    private char charAt(int index) {
        return name.charAt(index);
    }

    /** Returns the current internal position (mainly for debugging). */
    int getPos() {
        return pos;
    }

    /** Returns the underlying name. */
    String getName() {
        return name;
    }
}