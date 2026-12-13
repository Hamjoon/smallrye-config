package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit4 test suite for {@link NameIterator}.
 */
public class NameIteratorTest {

    /* ----------------------------------------------------- */
    /* Constructor validation                               */
    /* ----------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooLongName() {
        // MAX_LENGTH = 2048, create a string of length 2049
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNegativePosOtherThanMinusOne() {
        new NameIterator("foo.bar", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsPosBeyondLength() {
        new NameIterator("foo", 4);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsPosNotAtDelimiter() {
        // Position 0 points to 'f', not a delimiter
        new NameIterator("foo.bar", 0);
    }

    @Test
    public void constructorAcceptsPosAtDelimiter() {
        NameIterator it = new NameIterator("foo.bar", 3); // '.' is at index 3
        assertEquals(3, it.getPosition());
    }

    /* ----------------------------------------------------- */
    /* Basic cursor movement                                 */
    /* ----------------------------------------------------- */

    @Test
    public void goToEndAndStartWork() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd();
        assertEquals("a.b.c".length(), it.getPosition());
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void hasNextAndHasPreviousReflectPosition() {
        NameIterator it = new NameIterator("x");
        // initially at -1
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* ----------------------------------------------------- */
    /* Segment navigation helpers                           */
    /* ----------------------------------------------------- */

    @Test
    public void getNextEndFindsDelimiterCorrectly() {
        NameIterator it = new NameIterator("foo.bar");
        // start at -1, next end should be index of '.'
        assertEquals(3, it.getNextEnd());
    }

    @Test
    public void getPreviousStartFindsStartOfPreviousSegment() {
        NameIterator it = new NameIterator("foo.bar");
        it.goToEnd(); // position == length == 7
        // previous start should be after the '.' i.e., index 4
        assertEquals(4, it.getPreviousStart());
    }

    @Test
    public void getAllPreviousSegmentsWorks() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.goToEnd();
        // move back one segment
        it.previous();
        assertEquals("alpha.beta", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithAppendsSuffix() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        it.previous(); // now cursor is at the start of "three"
        assertEquals("one.two", it.getAllPreviousSegmentsWith("suffix"));
        // When at start (position -1) the suffix alone should be returned
        NameIterator it2 = new NameIterator("single");
        it2.goToStart();
        assertEquals("suffixOnly", it2.getAllPreviousSegmentsWith("suffixOnly"));
    }

    /* ----------------------------------------------------- */
    /* Segment equality (next)                              */
    /* ----------------------------------------------------- */

    @Test
    public void nextSegmentEqualsSimple() {
        NameIterator it = new NameIterator("first.second.third");
        assertTrue(it.nextSegmentEquals("first"));
        assertTrue(it.nextSegmentEquals("second"));
        assertTrue(it.nextSegmentEquals("third"));
        assertFalse(it.nextSegmentEquals("nonexistent"));
    }

    @Test
    public void nextSegmentEqualsWithQuotes() {
        // The quoted segment contains a dot that must NOT be treated as delimiter
        NameIterator it = new NameIterator("a.\"b.c\".d");
        assertTrue(it.nextSegmentEquals("a"));
        assertTrue(it.nextSegmentEquals("b.c"));
        assertTrue(it.nextSegmentEquals("d"));
    }

    @Test
    public void nextSegmentEqualsWithEscapedDot() {
        // Backslash escapes the dot, making it part of the segment
        NameIterator it = new NameIterator("one.t\\wo.three");
        assertTrue(it.nextSegmentEquals("one"));
        assertTrue(it.nextSegmentEquals("t.wo"));
        assertTrue(it.nextSegmentEquals("three"));
    }

    @Test
    public void nextSegmentEqualsPartialMatchesFail() {
        NameIterator it = new NameIterator("abc.def");
        // "ab" is shorter than the segment "abc"
        assertFalse(it.nextSegmentEquals("ab"));
        // "abcd" is longer than the segment "abc"
        assertFalse(it.nextSegmentEquals("abcd"));
    }

    /* ----------------------------------------------------- */
    /* Segment extraction (next)                            */
    /* ----------------------------------------------------- */

    @Test
    public void getNextSegmentSimple() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("a", it.getNextSegment());
        assertEquals("b", it.getNextSegment());
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void getNextSegmentWithQuotesAndEscapes() {
        NameIterator it = new NameIterator("p.\"q.r\".s\\t");
        assertEquals("p", it.getNextSegment());
        assertEquals("q.r", it.getNextSegment());
        assertEquals("st", it.getNextSegment()); // escaped backslash makes 't' part of segment
    }

    @Test
    public void getNextSegmentWithStringBuilder() {
        NameIterator it = new NameIterator("x.y");
        StringBuilder sb = new StringBuilder("prefix-");
        it.getNextSegment(sb);
        assertEquals("prefix-x", sb.toString());
        it.getNextSegment(sb);
        assertEquals("prefix-x-y", sb.toString());
    }

    /* ----------------------------------------------------- */
    /* Segment equality (previous)                          */
    /* ----------------------------------------------------- */

    @Test
    public void previousSegmentEqualsSimple() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.goToEnd(); // position after "gamma"
        assertTrue(it.previousSegmentEquals("gamma"));
        it.previous(); // move to start of "beta"
        assertTrue(it.previousSegmentEquals("beta"));
        it.previous(); // move to start of "alpha"
        assertTrue(it.previousSegmentEquals("alpha"));
    }

    @Test
    public void previousSegmentEqualsWithQuotes() {
        NameIterator it = new NameIterator("x.\"y.z\".w");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("w"));
        it.previous(); // now at start of quoted segment
        assertTrue(it.previousSegmentEquals("y.z"));
        it.previous(); // now at start of "x"
        assertTrue(it.previousSegmentEquals("x"));
    }

    @Test
    public void previousSegmentEqualsWithEscapedDot() {
        NameIterator it = new NameIterator("one.t\\wo.three");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("three"));
        it.previous();
        assertTrue(it.previousSegmentEquals("t.wo"));
        it.previous();
        assertTrue(it.previousSegmentEquals("one"));
    }

    /* ----------------------------------------------------- */
    /* Segment extraction (previous)                         */
    /* ----------------------------------------------------- */

    @Test
    public void getPreviousSegmentSimple() {
        NameIterator it = new NameIterator("first.second.third");
        it.goToEnd();
        assertEquals("third", it.getPreviousSegment());
        it.previous();
        assertEquals("second", it.getPreviousSegment());
        it.previous();
        assertEquals("first", it.getPreviousSegment());
    }

    @Test
    public void getPreviousSegmentWithQuotesAndEscapes() {
        NameIterator it = new NameIterator("a.\"b.c\".d\\e");
        it.goToEnd();
        assertEquals("de", it.getPreviousSegment()); // escaped backslash makes 'e' part of same segment
        it.previous();
        assertEquals("b.c", it.getPreviousSegment());
        it.previous();
        assertEquals("a", it.getPreviousSegment());
    }

    /* ----------------------------------------------------- */
    /* Cursor movement (next / previous)                    */
    /* ----------------------------------------------------- */

    @Test
    public void nextAdvancesToNextSegmentEnd() {
        NameIterator it = new NameIterator("seg1.seg2.seg3");
        it.next(); // moves to end of first segment (index of '.')
        assertEquals(4, it.getPosition()); // after "seg1"
        it.next(); // moves to end of second segment
        assertEquals(9, it.getPosition()); // after "seg2"
    }

    @Test
    public void nextMultipleSegments() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(3);
        // after three segments we should be at the delimiter before the last segment
        assertEquals(6, it.getPosition()); // index of '.' before "d"
        it.next();
        assertEquals(7, it.getPosition()); // end of string
    }

    @Test
    public void previousMovesBackwardsCorrectly() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd(); // position = length = 13
        it.previous(); // should land at start of "three"
        assertEquals(9, it.getPosition()); // index of 't' in "three"
        it.previous(); // start of "two"
        assertEquals(4, it.getPosition());
        it.previous(); // start of "one"
        assertEquals(0, it.getPosition());
    }

    @Test(expected = NoSuchElementException.class)
    public void nextThrowsWhenNoMoreSegments() {
        NameIterator it = new NameIterator("solo");
        it.next(); // moves to end of the only segment (position == length)
        // next call should fail because there is no further segment
        it.next();
    }

    /* ----------------------------------------------------- */
    /* Miscellaneous public methods                         */
    /* ----------------------------------------------------- */

    @Test
    public void getNameReturnsOriginalString() {
        String name = "my.config.key";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }

    @Test
    public void toStringShowsCursorCorrectly() {
        NameIterator it = new NameIterator("a.b.c");
        // at start
        assertEquals("*a.b.c", it.toString());

        it.next(); // after first segment (position 2, the '.' after "a")
        assertEquals("a* b.c".replace(" ", ""), it.toString()); // expected "a* b.c" without spaces -> "a* b.c"? Actually format: substring(0,pos) + '*' + substring(pos+1)
        // pos = 2, name = "a.b.c"
        // substring(0,2) = "a."
        // substring(3) = "b.c"
        // result = "a.*b.c"
        assertEquals("a.*b.c", it.toString());

        it.goToEnd();
        assertEquals("a.b.c*", it.toString());
    }

    @Test
    public void appendToAppendsAllPreviousSegments() {
        NameIterator it = new NameIterator("first.second.third");
        it.next(); // after first segment
        it.next(); // after second segment
        StringBuilder sb = new StringBuilder();
        it.appendTo(sb);
        assertEquals("first.second", sb.toString());
    }

    /* ----------------------------------------------------- */
    /* Edge cases                                            */
    /* ----------------------------------------------------- */

    @Test
    public void emptyNameWorks() {
        NameIterator it = new NameIterator("");
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getNextSegment());
        assertEquals("", it.getPreviousSegment());
        assertEquals("*", it.toString());
    }

    @Test
    public void nameWithOnlyDelimiter() {
        NameIterator it = new NameIterator(".");
        assertTrue(it.hasNext());
        assertEquals("", it.getNextSegment()); // empty segment before delimiter
        it.next();
        assertEquals("", it.getNextSegment()); // empty segment after delimiter
    }
}
