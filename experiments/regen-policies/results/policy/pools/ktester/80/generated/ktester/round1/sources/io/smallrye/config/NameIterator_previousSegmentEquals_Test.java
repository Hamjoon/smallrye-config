package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_previousSegmentEquals_Test {

    private NameIterator iterator;

    /**
     * Maximum length of a name that can be created – used by the test suite.
     */
    public static final int MAX_LENGTH = 1024;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh iterator for each test; the concrete name is set inside each test
        iterator = null;
    }

    @AfterEach
    void teardownAfterEach() {
        iterator = null;
    }

    private static Stream<Arguments> simpleEqualityProvider() {
        return Stream.of(
                Arguments.of("foo.bar.baz", "bar", true),
                Arguments.of("foo.bar.baz", "baz", false));
    }

    private static Stream<Arguments> offsetLengthProvider() {
        return Stream.of(
                // true: compare "beta" with substring "bet" (offs 0, len 3) -> true
                Arguments.of("alpha.beta.gamma", "betamax", 0, 3, true),
                // false: compare "beta" with substring "max" (offs 3, len 3) -> false
                Arguments.of("alpha.beta.gamma", "betamax", 3, 3, false),
                // false: compare with length 2 ("be") -> false
                Arguments.of("alpha.beta.gamma", "betamax", 0, 2, false),
                // false: length 7 (full "betamax") -> false
                Arguments.of("alpha.beta.gamma", "betamax", 0, 7, false));
    }

    private static Stream<Arguments> invalidOffsetLengthProvider() {
        return Stream.of(
                Arguments.of("x.y.z", "xyz", -1, 2),
                Arguments.of("x.y.z", "xyz", 1, -2),
                Arguments.of("x.y.z", "xyz", 2, 5));
    }

    private static Stream<Arguments> emptySegmentProvider() {
        return Stream.of(
                // empty previous segment matches ""
                Arguments.of(".foo.bar", "", true),
                // empty previous segment does not match "foo"
                Arguments.of(".foo.bar", "foo", false));
    }

    private static Stream<Arguments> emptyOtherProvider() {
        return Stream.of(
                // previous segment is empty
                Arguments.of("x..y", "", true),
                // mismatch
                Arguments.of("x..y", "nonempty", false));
    }

    // ---------- Equality of previous segment (simple case) ----------
    @ParameterizedTest(name = "[{index}] previousSegmentEquals({1}) => {2}")
    @MethodSource("simpleEqualityProvider")
    void previousSegmentEquals_simpleEquality(String name, String other, boolean expected) {
        iterator = new NameIterator(name);
        // Move to the third segment (or end if fewer)
        iterator.next(); // first segment
        iterator.next(); // second segment – now previous is the first
        assertEquals(expected, iterator.previousSegmentEquals(other));
    }

    // ---------- Equality with offsets and length (delegated overload) ----------
    @ParameterizedTest(name = "[{index}] previousSegmentEquals({1}, offs={2}, len={3}) => {4}")
    @MethodSource("offsetLengthProvider")
    void previousSegmentEquals_offsetLength(String name, String other, int offs, int len, boolean expected) {
        iterator = new NameIterator(name);
        iterator.next(); // first
        iterator.next(); // second – previous segment is the first
        assertEquals(expected, iterator.previousSegmentEquals(other, offs, len));
    }

    // ---------- Edge cases – start of iterator ----------
    @Test
    void previousSegmentEquals_startThrowsNoSuchElementException() {
        iterator = new NameIterator("single");
        assertThrows(NoSuchElementException.class, () -> iterator.previousSegmentEquals("single"));
    }

    @Test
    void previousSegmentEquals_startThenGoToStartThrowsNoSuchElementException() {
        iterator = new NameIterator("a.b");
        iterator.next(); // now at "b"
        iterator.goToStart();
        assertThrows(NoSuchElementException.class, () -> iterator.previousSegmentEquals("a"));
    }

    // ---------- Invalid arguments – offsets/length out of bounds ----------
    @ParameterizedTest(name = "[{index}] previousSegmentEquals invalid offs={1} len={2}")
    @MethodSource("invalidOffsetLengthProvider")
    void previousSegmentEquals_invalidOffsets(String name, String other, int offs, int len) {
        iterator = new NameIterator(name);
        iterator.next(); // first
        iterator.next(); // second – previous segment exists
        assertThrows(IllegalArgumentException.class,
                () -> iterator.previousSegmentEquals(other, offs, len));
    }

    // ---------- Null argument handling ----------
    @Test
    void previousSegmentEquals_nullOther_throwsNPE() {
        iterator = new NameIterator("a.b");
        iterator.next(); // on "b"
        assertThrows(NullPointerException.class, () -> iterator.previousSegmentEquals(null));
    }

    // ---------- Maximum length guard ----------
    @Test
    void previousSegmentEquals_withinMaxLength_returnsTrue() {
        iterator = new NameIterator("segment1.segment2.segment3");
        iterator.next(); // segment2
        iterator.next(); // segment3
        assertTrue(iterator.previousSegmentEquals("segment2"));
    }

    @Test
    void previousSegmentEquals_nameAtMaxLength_noPrevious_throwsNoSuchElementException() {
        // Build a name of exactly MAX_LENGTH characters without any dot
        char[] chars = new char[NameIterator.MAX_LENGTH];
        java.util.Arrays.fill(chars, 'a');
        String longName = new String(chars);
        iterator = new NameIterator(longName);
        // No delimiter ⇒ only one segment ⇒ no previous segment
        assertThrows(NoSuchElementException.class, () -> iterator.previousSegmentEquals("a"));
    }

    // ---------- Empty segment handling ----------
    @ParameterizedTest(name = "[{index}] empty previous segment compare \"{1}\" => {2}")
    @MethodSource("emptySegmentProvider")
    void previousSegmentEquals_emptyPreviousSegment(String name, String other, boolean expected) {
        iterator = new NameIterator(name);
        iterator.next(); // first (empty) segment before first dot
        iterator.next(); // second segment ("foo")
        assertEquals(expected, iterator.previousSegmentEquals(other));
    }

    // ---------- Trailing delimiter scenario ----------
    @Test
    void previousSegmentEquals_trailingDelimiterEmptyPrevious() {
        iterator = new NameIterator("foo.bar.");
        iterator.goToEnd(); // positioned after the empty last segment
        assertTrue(iterator.previousSegmentEquals(""));
    }

    // ---------- Unicode characters ----------
    @Test
    void previousSegmentEquals_unicodeMatch() {
        iterator = new NameIterator("café.naïve");
        iterator.next(); // move to "naïve"
        assertTrue(iterator.previousSegmentEquals("café"));
    }

    @Test
    void previousSegmentEquals_unicodeMismatch() {
        iterator = new NameIterator("café.naïve");
        iterator.next(); // move to "naïve"
        assertFalse(iterator.previousSegmentEquals("cafe"));
    }

    // ---------- Case sensitivity ----------
    @Test
    void previousSegmentEquals_caseSensitiveMismatch() {
        iterator = new NameIterator("Case.Test");
        iterator.next(); // move to "Test"
        assertFalse(iterator.previousSegmentEquals("case"));
    }

    // ---------- Previous after goToEnd ----------
    @Test
    void previousSegmentEquals_afterGoToEnd() {
        iterator = new NameIterator("one.two.three");
        iterator.goToEnd(); // after "three"
        assertTrue(iterator.previousSegmentEquals("three"));
    }

    // ---------- Multiple previous calls ----------
    @Test
    void previousSegmentEquals_multiplePreviousCalls() {
        iterator = new NameIterator("a.b.c");
        iterator.next(); // b
        iterator.next(); // c
        iterator.previous(); // back to b
        iterator.previous(); // back to a
        iterator.next(); // now on b again
        assertTrue(iterator.previousSegmentEquals("a"));
    }

    // ---------- Empty other string ----------
    @ParameterizedTest(name = "[{index}] previousSegmentEquals empty other \"{1}\" => {2}")
    @MethodSource("emptyOtherProvider")
    void previousSegmentEquals_emptyOtherString(String name, String other, boolean expected) {
        iterator = new NameIterator(name);
        // Move to the last segment
        while (iterator.hasNext()) {
            iterator.next();
        }
        assertEquals(expected, iterator.previousSegmentEquals(other));
    }

    // ---------- Previous after moving to start then calling previousSegmentEquals ----------
    @Test
    void previousSegmentEquals_noPreviousAfterBackToStart() {
        iterator = new NameIterator("solo");
        iterator.next(); // on "solo"
        iterator.previous(); // back to start
        assertThrows(NoSuchElementException.class,
                () -> iterator.previousSegmentEquals("solo"));
    }

    // ---------- Empty name string handling ----------
    @Test
    void previousSegmentEquals_emptyName_throwsNoSuchElementException() {
        iterator = new NameIterator("");
        assertThrows(NoSuchElementException.class, () -> iterator.previousSegmentEquals("any"));
    }
}