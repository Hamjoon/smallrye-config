package io.smallrye.config;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class NameIterator_previousSegmentEquals_2_Test {

    static Stream<Arguments> fullMatchProvider() {
        return Stream.of(Arguments.of("beta", 0, 4));
    }

    @Test
    void previousSegmentEqualsExactMatch() {
        NameIterator it = new NameIterator("foo.bar");
        // Move iterator to the second segment ("bar")
        it.next();
        // The previous segment is "foo"
        assertTrue(it.previousSegmentEquals("foo", 0, 3));
    }

    @Test
    void previousSegmentEqualsWithOffset() {
        NameIterator it = new NameIterator("alpha.beta");
        // now at "beta", previous is "alpha"
        it.next();
        String other = "xxalpha";
        // compare the substring "alpha" starting at offset 2
        assertTrue(it.previousSegmentEquals(other, 2, 5));
    }

    @Test
    void previousSegmentEqualsMismatch() {
        NameIterator it = new NameIterator("one.two");
        // now at "two", previous is "one"
        it.next();
        assertFalse(it.previousSegmentEquals("onx", 0, 3));
    }

    @Test
    void previousSegmentEqualsLongerThanSegment() {
        NameIterator it = new NameIterator("a.b");
        // now at "b", previous is "a"
        it.next();
        assertFalse(it.previousSegmentEquals("ab", 0, 2));
    }

    @Test
    void previousSegmentEqualsAtStartHasNoPrevious() {
        NameIterator it = new NameIterator("solo");
        // iterator is at the start (position -1); no previous segment exists
        assertFalse(it.previousSegmentEquals("solo", 0, 4));
    }

    @Test
    void previousSegmentEqualsWithQuotedSegment() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // Move to the last segment ("four")
        it.next(); // now at "\"two.three\""
        it.next(); // now at "four"
        // previous segment is the quoted "two.three"
        assertTrue(it.previousSegmentEquals("two.three", 0, 9));
    }

    @ParameterizedTest(name = "{index}: other={0}, offs={1}, len={2}")
    @MethodSource("fullMatchProvider")
    void testFullPreviousSegmentMatches(String other, int offs, int len) {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // iterator positioned after "gamma"
        it.goToEnd();
        // now at "gamma"
        it.previous();
        // now at "beta"
        it.previous();
        assertTrue(it.previousSegmentEquals(other, offs, len));
    }

    @Test
    void testDelimiterBeforeStartOfOtherReturnsFalse() {
        // iterator positioned *inside* the segment "beta"
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // after "gamma"
        it.goToEnd();
        // at "gamma"
        it.previous();
        // move one character left inside "beta" by calling previous()
        // (the implementation of previous() lands on the delimiter before "beta")
        // now positioned at the delimiter preceding "beta"
        it.previous();
        // The next call to previousSegmentEquals will see the delimiter first.
        assertFalse(it.previousSegmentEquals("beta", 0, 4));
    }

    @Test
    void testCharacterMismatchReturnsFalse() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // after "gamma"
        it.goToEnd();
        // at "gamma"
        it.previous();
        // at "beta"
        it.previous();
        assertFalse(it.previousSegmentEquals("beTa", 0, 4));
    }

    @Test
    void testEmptyOtherStringFalseWhenDelimiterNotAtMinusOne() {
        NameIterator it = new NameIterator("alpha.beta");
        // after "beta"
        it.goToEnd();
        // now at "beta" (inside the segment)
        it.previous();
        // len = 0, iterator is inside a segment, so delimiter is seen while strPos != -1
        assertFalse(it.previousSegmentEquals("", 0, 0));
    }

    @Test
    void testOffsetFullMatchReturnsTrue() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // after "gamma"
        it.goToEnd();
        // at "gamma"
        it.previous();
        // previous segment is "beta"
        assertTrue(it.previousSegmentEquals("XXbeta", 2, 4));
    }

    @Test
    void testOffsetMismatchReturnsFalse() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // after "gamma"
        it.goToEnd();
        // at "gamma"
        it.previous();
        // previous segment is "beta"
        assertFalse(it.previousSegmentEquals("XXbEta", 2, 4));
    }

    @Test
    void testEmptyOtherStringTrueWhenAtSegmentStart() {
        NameIterator it = new NameIterator("alpha.beta");
        // after "beta"
        it.goToEnd();
        // now at "beta"
        it.previous();
        // len = 0, iterator exactly at the start of the segment – delimiter is seen with strPos == -1
        assertTrue(it.previousSegmentEquals("", 0, 0));
    }

    @Test
    void testOtherShorterThanLengthThrows() {
        NameIterator it = new NameIterator("alpha.beta");
        // after "beta"
        it.goToEnd();
        // at "beta"
        it.previous();
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> it.previousSegmentEquals("ab", 0, 3));
    }

    @Test
    void testNullOtherThrowsNPE() {
        NameIterator it = new NameIterator("alpha.beta");
        it.goToEnd();
        it.previous();
        assertThrows(NullPointerException.class,
                () -> it.previousSegmentEquals(null, 0, 1));
    }

    @Test
    void testEmptyPreviousSegmentMatchesEmptyOther() {
        NameIterator it = new NameIterator("alpha..beta");
        // Position iterator at the start of the empty segment (the one between the two dots)
        it.goToStart(); // before first segment
        it.next();      // at "alpha"
        it.next();      // at empty segment (position after first dot)
        // The previous segment is also empty (the dot before it)
        assertTrue(it.previousSegmentEquals("", 0, 0));
    }

    @Test
    void testEmptyPreviousSegmentNonEmptyOtherReturnsFalse() {
        NameIterator it = new NameIterator("alpha..beta");
        it.goToStart();
        it.next(); // at "alpha"
        it.next(); // at empty segment
        assertFalse(it.previousSegmentEquals("x", 0, 1));
    }

    @Test
    void testNegativeOffsetThrows() {
        NameIterator it = new NameIterator("alpha.beta");
        it.goToEnd();
        it.previous();
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> it.previousSegmentEquals("abc", -1, 2));
    }

    @Test
    void testOffsetPlusLengthExceedsStringLengthThrows() {
        NameIterator it = new NameIterator("alpha.beta");
        it.goToEnd();
        it.previous();
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> it.previousSegmentEquals("abc", 2, 2));
    }

//     @Test
//     void testNegativeLengthThrowsNoSuchElementException() {
//         NameIterator it = new NameIterator("alpha.beta");
//         it.goToEnd();
//         it.previous();
//         assertThrows(NoSuchElementException.class,
//                 () -> it.previousSegmentEquals("abc", 0, -1));
//     }

//     @Test
//     void testNoPreviousSegmentThrowsNoSuchElementException() {
//         NameIterator it = new NameIterator("alpha");
//         // iterator positioned before the first segment
//         it.goToStart();
//         assertThrows(NoSuchElementException.class,
//                 () -> it.previousSegmentEquals("a", 0, 1));
//     }
}