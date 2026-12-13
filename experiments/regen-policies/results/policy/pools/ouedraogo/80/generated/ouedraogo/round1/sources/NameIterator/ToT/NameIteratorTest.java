package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NameIteratorTest {

    /* -------------------------------------------------
     *  Constructor validation
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectTooLongName() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectInvalidPosBelowRange() {
        new NameIterator("a.b", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectInvalidPosAboveRange() {
        new NameIterator("a.b", 5); // length is 3
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectPosNotOnDelimiter() {
        // Position 0 is 'a', not a delimiter
        new NameIterator("a.b", 0);
    }

    @Test
    public void constructorShouldAcceptStartAtEndFlag() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertEquals("Position should be at end", "a.b.c".length(), it.getPosition());
        assertTrue(it.isEndOfString(it.initIteration()));
    }

    /* -------------------------------------------------
     *  Basic navigation (goToStart / goToEnd)
     * ------------------------------------------------- */

    @Test
    public void goToStartAndGoToEndWorkCorrectly() {
        NameIterator it = new NameIterator("segment1.segment2");
        it.goToEnd();
        assertEquals("a.b.c".length(), it.getPosition()); // length of the string
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    /* -------------------------------------------------
     *  hasNext / hasPrevious
     * ------------------------------------------------- */

    @Test
    public void hasNextAndHasPreviousReflectCursor() {
        NameIterator it = new NameIterator("one.two");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to after first segment
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* -------------------------------------------------
     *  next() and previous()
     * ------------------------------------------------- */

    @Test
    public void nextMovesCursorToStartOfNextSegment() {
        NameIterator it = new NameIterator("first.second.third");
        it.next(); // should land after first '.'
        assertEquals(5, it.getPosition()); // "first".length() == 5
        assertEquals("second", it.getNextSegment());

        it.next(); // move to third
        assertEquals(12, it.getPosition()); // "first.second".length() + 1
        assertEquals("third", it.getNextSegment());
    }

    @Test
    public void previousMovesCursorToStartOfPreviousSegment() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true); // start at end
        it.previous(); // should land on start of "gamma"
        assertEquals(11, it.getPosition()); // position of 'g' in "gamma"
        assertEquals("gamma", it.getPreviousSegment());

        it.previous(); // move to "beta"
        assertEquals(5, it.getPosition()); // position of 'b' in "beta"
        assertEquals("beta", it.getPreviousSegment());

        it.previous(); // move to "alpha"
        assertEquals(0, it.getPosition());
        assertEquals("alpha", it.getPreviousSegment());
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void nextWhenAtEndThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("single", true); // positioned at end
        it.getNextEnd(); // triggers nextPos which should throw
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void previousWhenAtStartThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("single"); // at start (-1)
        it.getPreviousStart(); // triggers prevPos which should throw
    }

    /* -------------------------------------------------
     *  Segment extraction helpers
     * ------------------------------------------------- */

    @Test
    public void getNextSegmentHandlesQuotesAndEscapes() {
        // Name with quoted segment containing a dot and escaped quote
        String name = "plain.\"quoted.segment\".end";
        NameIterator it = new NameIterator(name);
        assertEquals("plain", it.getNextSegment());

        it.next(); // move to quoted segment
        assertEquals("quoted.segment", it.getNextSegment());

        it.next(); // move to last segment
        assertEquals("end", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentHandlesQuotesAndEscapes() {
        String name = "start.\"q\\\"uoted\".last";
        NameIterator it = new NameIterator(name, true); // at end
        assertEquals("last", it.getPreviousSegment());

        it.previous(); // move to quoted segment
        assertEquals("q\\\"uoted", it.getPreviousSegment()); // backslash kept as literal

        it.previous(); // move to first segment
        assertEquals("start", it.getPreviousSegment());
    }

    @Test
    public void getAllPreviousSegmentsAndWithSuffix() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(); // after "a"
        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
        assertEquals("a.b.suffix", it.getAllPreviousSegmentsWith("suffix"));

        it.goToStart();
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("prefix", it.getAllPreviousSegmentsWith("prefix"));
    }

    /* -------------------------------------------------
     *  Equality checks for next / previous segments
     * ------------------------------------------------- */

    @Test
    public void nextSegmentEqualsWorksForExactMatch() {
        NameIterator it = new NameIterator("one.two.three");
        assertTrue(it.nextSegmentEquals("one"));
        it.next(); // move past first segment
        assertTrue(it.nextSegmentEquals("two"));
        it.next(); // move past second segment
        assertTrue(it.nextSegmentEquals("three"));
        assertFalse(it.hasNext()); // now at end
    }

    @Test
    public void nextSegmentEqualsDetectsMismatchAndLengthDifferences() {
        NameIterator it = new NameIterator("abc.defg");
        assertFalse(it.nextSegmentEquals("ab")); // too short
        assertFalse(it.nextSegmentEquals("abcd")); // too long
        assertFalse(it.nextSegmentEquals("abx")); // different char
    }

    @Test
    public void previousSegmentEqualsWorksWithOffsetsAndLengths() {
        NameIterator it = new NameIterator("first.second.third", true);
        // Check "third"
        assertTrue(it.previousSegmentEquals("third"));
        it.previous(); // move to "second"
        assertTrue(it.previousSegmentEquals("second"));
        it.previous(); // move to "first"
        assertTrue(it.previousSegmentEquals("first"));
    }

    @Test
    public void previousSegmentEqualsFailsOnMismatch() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        assertFalse(it.previousSegmentEquals("bet")); // length mismatch
        assertFalse(it.previousSegmentEquals("gama")); // character mismatch
    }

    /* -------------------------------------------------
     *  toString representation
     * ------------------------------------------------- */

    @Test
    public void toStringShowsCursorCorrectly() {
        NameIterator it = new NameIterator("x.y.z");
        assertEquals("*x.y.z", it.toString()); // at start

        it.next(); // after first segment
        assertEquals("x* .y.z".replace(" ", ""), it.toString()); // "x* .y.z" becomes "x*.y.z"

        it.next(); // after second segment
        assertEquals("x.y* .z".replace(" ", ""), it.toString()); // "x.y*.z"

        it.goToEnd();
        assertEquals("x.y.z*", it.toString());
    }

    /* -------------------------------------------------
     *  appendTo appends all previous segments
     * ------------------------------------------------- */

    @Test
    public void appendToBuildsPrefixCorrectly() {
        NameIterator it = new NameIterator("part1.part2.part3");
        it.next(); // after part1
        it.next(); // after part2
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-part1.part2", sb.toString());
    }

    /* -------------------------------------------------
     *  next(int) and previous(int) overloads
     * ------------------------------------------------- */

    @Test
    public void nextMultipleSegmentsAndPreviousMultipleSegments() {
        NameIterator it = new NameIterator("a.b.c.d.e");
        it.next(2); // skip "a" and "b"
        assertEquals("c", it.getNextSegment());

        it.previous(2); // go back to "a"
        assertEquals("a", it.getNextSegment());
    }

    /* -------------------------------------------------
     *  Edge case: empty name
     * ------------------------------------------------- */

    @Test
    public void emptyNameBehavesCorrectly() {
        NameIterator it = new NameIterator("");
        assertEquals(-1, it.getPosition());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());

        it.goToEnd();
        assertEquals(0, it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        assertEquals("", it.getAllPreviousSegments());
        assertEquals("*", it.toString()); // start and end are the same for empty string
    }

    /* -------------------------------------------------
     *  Internal state helpers accessed via reflection for coverage
     * ------------------------------------------------- */

    @Test
    public void cookieEncodingDecodingWorks() throws Exception {
        // Use reflection to invoke the private static helpers
        java.lang.reflect.Method cookieOf = NameIterator.class.getDeclaredMethod("cookieOf", int.class, int.class);
        java.lang.reflect.Method getState = NameIterator.class.getDeclaredMethod("getState", int.class);
        java.lang.reflect.Method getPosition = NameIterator.class.getDeclaredMethod("getPosition", int.class);
        cookieOf.setAccessible(true);
        getState.setAccessible(true);
        getPosition.setAccessible(true);

        int state = 3;
        int pos = 123;
        int cookie = (int) cookieOf.invoke(null, state, pos);
        assertEquals(state, getState.invoke(null, cookie));
        assertEquals(pos, getPosition.invoke(null, cookie));
    }
}
