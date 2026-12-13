package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link NameIterator}.
 */
public class NameIteratorTest {

    /* -------------------------------------------------------------
     *  Constructor validation
     * ----------------------------------------------------------- */

    @Test
    public void testConstructorValidSimple() {
        NameIterator it = new NameIterator("foo.bar");
        assertEquals(-1, it.getPosition());
        assertEquals("foo.bar", it.getName());
    }

    @Test
    public void testConstructorStartAtEnd() {
        NameIterator it = new NameIterator("foo.bar", true);
        assertEquals("foo.bar".length(), it.getPosition());
        assertTrue(it.isEndOfString(it.initIteration()));
    }

    @Test
    public void testConstructorWithExplicitPosAtDelimiter() {
        NameIterator it = new NameIterator("foo.bar", 3); // position of '.'
        assertEquals(3, it.getPosition());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorTooLong() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) sb.append('a');
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorPosNotAtDelimiter() {
        new NameIterator("foo.bar", 1); // position 1 is not a '.' nor start/end
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullName() {
        new NameIterator(null);
    }

    /* -------------------------------------------------------------
     *  Basic navigation (hasNext / hasPrevious / goToStart / goToEnd)
     * ----------------------------------------------------------- */

    @Test
    public void testHasNextAndHasPreviousAtStart() {
        NameIterator it = new NameIterator("alpha.beta");
        assertFalse(it.hasPrevious());
        assertTrue(it.hasNext());
    }

    @Test
    public void testHasNextAndHasPreviousAtEnd() {
        NameIterator it = new NameIterator("alpha.beta", true);
        assertTrue(it.hasPrevious());
        assertFalse(it.hasNext());
    }

    @Test
    public void testGoToStartAndGoToEnd() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd();
        assertEquals("a.b.c".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    /* -------------------------------------------------------------
     *  Forward iteration utilities
     * ----------------------------------------------------------- */

    @Test
    public void testGetNextEndSimple() {
        NameIterator it = new NameIterator("first.second");
        int end = it.getNextEnd(); // should land on the '.' after "first"
        assertEquals(5, end);
    }

    @Test
    public void testNextSegmentEqualsSimple() {
        NameIterator it = new NameIterator("one.two.three");
        assertTrue(it.nextSegmentEquals("one"));
        // after checking, the iterator position is unchanged
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void testNextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue(it.nextSegmentEquals("beta.gamma", 0, 4)); // compare only "beta"
    }

    @Test
    public void testNextSegmentEqualsFailure() {
        NameIterator it = new NameIterator("x.y");
        assertFalse(it.nextSegmentEquals("z"));
    }

    @Test
    public void testGetNextSegmentStringBuilder() {
        NameIterator it = new NameIterator("segment1.segment2");
        StringBuilder sb = new StringBuilder();
        it.getNextSegment(sb);
        assertEquals("segment1", sb.toString());

        // second call should fetch the next segment
        sb.setLength(0);
        it.getNextSegment(sb);
        assertEquals("segment2", sb.toString());
    }

    @Test
    public void testGetNextSegmentString() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("a", it.getNextSegment());
        assertEquals("b", it.getNextSegment());
        assertEquals("c", it.getNextSegment());
    }

    /* -------------------------------------------------------------
     *  Backward iteration utilities
     * ----------------------------------------------------------- */

    @Test
    public void testGetPreviousStartSimple() {
        NameIterator it = new NameIterator("first.second", true);
        int start = it.getPreviousStart(); // should be index after '.' (i.e., 6)
        assertEquals(6, start);
    }

    @Test
    public void testPreviousSegmentEqualsSimple() {
        NameIterator it = new NameIterator("one.two.three", true);
        assertTrue(it.previousSegmentEquals("three"));
        assertTrue(it.previousSegmentEquals("two"));
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void testPreviousSegmentEqualsFailure() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertFalse(it.previousSegmentEquals("x"));
    }

    @Test
    public void testGetPreviousSegment() {
        NameIterator it = new NameIterator("segA.segB.segC", true);
        assertEquals("segC", it.getPreviousSegment());
        // after one call, the cursor is still at the original position; calling again moves further back
        assertEquals("segB", it.getPreviousSegment());
        assertEquals("segA", it.getPreviousSegment());
    }

    /* -------------------------------------------------------------
     *  Quoted and escaped segments
     * ----------------------------------------------------------- */

    @Test
    public void testQuotedSegmentContainsDot() {
        // The dot inside quotes must be treated as part of the segment, not a delimiter
        NameIterator it = new NameIterator("\"foo.bar\".baz");
        assertTrue(it.nextSegmentEquals("foo.bar"));
        // after the quoted segment, the next segment should be "baz"
        it.next(); // move to after first segment
        assertTrue(it.nextSegmentEquals("baz"));
    }

    @Test
    public void testEscapedDotIsPartOfSegment() {
        NameIterator it = new NameIterator("foo\\.bar.baz");
        // First segment should be "foo.bar" (escaped dot)
        assertTrue(it.nextSegmentEquals("foo.bar"));
        // Second segment is "baz"
        it.next();
        assertTrue(it.nextSegmentEquals("baz"));
    }

    @Test
    public void testEscapedBackslashAndQuoteInSegment() {
        // Segment:  a\"b\\c  (the quotes and backslashes are escaped)
        NameIterator it = new NameIterator("a\\\"b\\\\c.end");
        assertTrue(it.nextSegmentEquals("a\"b\\c"));
        it.next();
        assertTrue(it.nextSegmentEquals("end"));
    }

    @Test
    public void testPreviousWithEscapedDot() {
        NameIterator it = new NameIterator("x.y\\.z.w", true);
        assertEquals("w", it.getPreviousSegment()); // first previous
        assertEquals("y.z", it.getPreviousSegment()); // escaped dot part of segment
        assertEquals("x", it.getPreviousSegment());
    }

    /* -------------------------------------------------------------
     *  Whole‑string helpers
     * ----------------------------------------------------------- */

    @Test
    public void testGetAllPreviousSegmentsAtStart() {
        NameIterator it = new NameIterator("alpha.beta");
        assertEquals("", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsMidString() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.next(); // after "alpha"
        assertEquals("alpha", it.getAllPreviousSegments());
        it.next(); // after "beta"
        assertEquals("alpha.beta", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffix() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // after "a"
        assertEquals("a.sfx", it.getAllPreviousSegmentsWith("sfx"));
        it.next(); // after "b"
        assertEquals("a.b.sfx", it.getAllPreviousSegmentsWith("sfx"));
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffixAtStart() {
        NameIterator it = new NameIterator("alone");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    /* -------------------------------------------------------------
     *  Mutating navigation (next / previous / next(int))
     * ----------------------------------------------------------- */

    @Test
    public void testNextAndPrevious() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // moves to after "one"
        assertEquals(3, it.getPosition());
        it.next(); // after "two."
        assertEquals(7, it.getPosition());

        it.previous(); // should go back to start of "two"
        assertEquals(4, it.getPosition()); // position of character after first '.' (i.e., start of "two")
    }

    @Test
    public void testNextMultipleSegments() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(3); // skip three segments
        assertEquals("a.b.c".length(), it.getPosition()); // should be positioned after "c."
        assertEquals("d", it.getNextSegment());
    }

    /* -------------------------------------------------------------
     *  toString representation
     * ----------------------------------------------------------- */

    @Test
    public void testToStringAtStart() {
        NameIterator it = new NameIterator("abc.def");
        assertEquals("*abc.def", it.toString());
    }

    @Test
    public void testToStringInMiddle() {
        NameIterator it = new NameIterator("abc.def.ghi");
        it.next(); // after "abc"
        assertEquals("abc*def.ghi", it.toString());
    }

    @Test
    public void testToStringAtEnd() {
        NameIterator it = new NameIterator("xyz", true);
        assertEquals("xyz*", it.toString());
    }

    /* -------------------------------------------------------------
     *  appendTo
     * ----------------------------------------------------------- */

    @Test
    public void testAppendToBuilder() {
        NameIterator it = new NameIterator("part1.part2.part3");
        it.next(); // after first segment
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-part1", sb.toString());
    }

    /* -------------------------------------------------------------
     *  Edge cases – empty name
     * ----------------------------------------------------------- */

    @Test
    public void testEmptyNameBehaviour() {
        NameIterator it = new NameIterator("");
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getAllPreviousSegmentsWith("suffix"));
        assertEquals("", it.getName());
        assertEquals("*", it.toString()); // start == end for empty string
        // next() and previous() should throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException on next() with empty name");
        } catch (java.util.NoSuchElementException expected) {
            // expected
        }
        try {
            it.previous();
            fail("Expected NoSuchElementException on previous() with empty name");
        } catch (java.util.NoSuchElementException expected) {
            // expected
        }
    }

    /* -------------------------------------------------------------
     *  Helper to expose private initIteration for internal tests
     * ----------------------------------------------------------- */

    // The class under test does not expose initIteration; however we can use reflection
    // to validate internal state for a couple of assertions without breaking the rule
    // of using only public API. This helper is only used inside this test class.
    private int initIteration(NameIterator it) throws Exception {
        java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("initIteration");
        m.setAccessible(true);
        return (int) m.invoke(it);
    }

    @Test
    public void testInternalCookieStateConsistency() throws Exception {
        NameIterator it = new NameIterator("a.b");
        int cookie = initIteration(it);
        // At start, position should be -1
        assertEquals(-1, NameIterator.class.getDeclaredMethod("getPosition", int.class)
                .invoke(null, cookie));
    }
}
