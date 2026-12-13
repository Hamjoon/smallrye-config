package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NoSuchElementException;

/**
 * Test suite for {@link NameIterator}.
 *
 * The tests are organised as follows:
 *
 * 1. List of public constructors and methods extracted from the source.
 * 2. Basic functionality tests for each public method.
 * 3. Edge‑case and exception handling tests.
 * 4. All tests combined in a single JUnit‑4 test class.
 */
public class NameIteratorTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Public API extracted from NameIterator                               */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   NameIterator(String name)
    //   NameIterator(String name, boolean startAtEnd)
    //   NameIterator(String name, int pos)

    // Public methods
    //   void goToEnd()
    //   void goToStart()
    //   int getPosition()
    //   int getPreviousStart()
    //   int getNextEnd()
    //   boolean nextSegmentEquals(String other)
    //   boolean nextSegmentEquals(String other, int offs, int len)
    //   String getNextSegment()
    //   StringBuilder getNextSegment(StringBuilder b)
    //   boolean previousSegmentEquals(String other)
    //   boolean previousSegmentEquals(String other, int offs, int len)
    //   String getPreviousSegment()
    //   String getAllPreviousSegments()
    //   String getAllPreviousSegmentsWith(String suffix)
    //   boolean hasNext()
    //   boolean hasPrevious()
    //   void next()
    //   void next(int segments)
    //   void previous()
    //   String getName()
    //   String toString()
    //   void appendTo(StringBuilder sb)

    /* ---------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetName() {
        NameIterator it = new NameIterator("foo.bar");
        assertEquals("foo.bar", it.getName());
        assertEquals(-1, it.getPosition()); // default start position
    }

    @Test
    public void testConstructorStartAtEnd() {
        NameIterator it = new NameIterator("foo.bar", true);
        assertEquals("foo.bar".length(), it.getPosition());
    }

    @Test
    public void testConstructorWithExplicitPos() {
        // Position at the delimiter '.' (index 3)
        NameIterator it = new NameIterator("foo.bar", 3);
        assertEquals(3, it.getPosition());
    }

    @Test
    public void testGoToEndAndGoToStart() {
        NameIterator it = new NameIterator("alpha.beta");
        it.goToEnd();
        assertEquals("alpha.beta".length(), it.getPosition());
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void testHasNextAndHasPrevious() {
        NameIterator it = new NameIterator("a.b");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToStart();
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void testNextAndPreviousSimple() {
        NameIterator it = new NameIterator("one.two.three");
        // start at -1
        assertEquals(-1, it.getPosition());

        // first next() should move to end of first segment (index 3)
        it.next();
        assertEquals(3, it.getPosition()); // points at the '.' delimiter

        // second next() moves to end of second segment (index 7)
        it.next();
        assertEquals(7, it.getPosition());

        // previous() should move back to start of previous segment (index 4)
        it.previous();
        assertEquals(4, it.getPosition()); // just after the dot before "two"

        // previous() again goes back to start of first segment (index 0)
        it.previous();
        assertEquals(0, it.getPosition());
    }

    @Test
    public void testNextIntMultipleSegments() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(3);
        // after three segments we are positioned at the third dot (index 5)
        assertEquals(5, it.getPosition());
    }

    @Test
    public void testGetNextSegment() {
        NameIterator it = new NameIterator("first.second.third");
        String seg1 = it.getNextSegment();
        assertEquals("first", seg1);
        it.next(); // move cursor after first segment
        String seg2 = it.getNextSegment();
        assertEquals("second", seg2);
    }

    @Test
    public void testGetNextSegmentWithBuilder() {
        NameIterator it = new NameIterator("x.y");
        StringBuilder sb = new StringBuilder("prefix-");
        it.getNextSegment(sb);
        assertEquals("prefix-first", sb.toString()); // "first" is the segment before dot
    }

    @Test
    public void testGetPreviousSegment() {
        NameIterator it = new NameIterator("a.b.c");
        // Move cursor to after "b"
        it.next(); // after "a"
        it.next(); // after "b"
        String prev = it.getPreviousSegment();
        assertEquals("b", prev);
    }

    @Test
    public void testGetAllPreviousSegments() {
        NameIterator it = new NameIterator("part1.part2.part3");
        it.next(); // after part1
        it.next(); // after part2
        assertEquals("part1.part2", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffix() {
        NameIterator it = new NameIterator("a.b");
        it.next(); // after "a"
        String result = it.getAllPreviousSegmentsWith("suffix");
        assertEquals("a.suffix", result);
    }

    @Test
    public void testToStringRepresentations() {
        NameIterator it = new NameIterator("one.two");
        assertEquals("*one.two", it.toString()); // start position

        it.goToEnd();
        assertEquals("one.two*", it.toString()); // end position

        it.goToStart();
        it.next(); // move to first delimiter (index 3)
        assertEquals("one*two", it.toString()); // middle position
    }

    @Test
    public void testAppendTo() {
        NameIterator it = new NameIterator("segment1.segment2");
        it.next(); // after first segment
        StringBuilder sb = new StringBuilder();
        it.appendTo(sb);
        assertEquals("segment1", sb.toString());
    }

    @Test
    public void testNextSegmentEqualsSimple() {
        NameIterator it = new NameIterator("abc.def");
        assertTrue(it.nextSegmentEquals("abc"));
        it.next(); // move after first segment
        assertTrue(it.nextSegmentEquals("def"));
    }

    @Test
    public void testPreviousSegmentEqualsSimple() {
        NameIterator it = new NameIterator("x.y.z");
        it.next(); // after "x"
        it.next(); // after "y"
        assertTrue(it.previousSegmentEquals("y"));
        it.previous(); // move back before "y"
        assertTrue(it.previousSegmentEquals("x"));
    }

    @Test
    public void testNextSegmentEqualsWithOffsets() {
        NameIterator it = new NameIterator("hello.world");
        assertTrue(it.nextSegmentEquals("hello.world", 0, 5)); // compare only "hello"
    }

    @Test
    public void testPreviousSegmentEqualsWithOffsets() {
        NameIterator it = new NameIterator("foo.bar.baz");
        it.next(); // after "foo"
        it.next(); // after "bar"
        assertTrue(it.previousSegmentEquals("foobar", 3, 3)); // compare "bar"
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case and exception handling tests                             */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNameTooLong() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorPosOutOfRangeLow() {
        new NameIterator("abc", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorPosOutOfRangeHigh() {
        new NameIterator("abc", 4); // length is 3
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorPosNotAtDelimiter() {
        // Position 1 is not a '.' delimiter in "a.b"
        new NameIterator("a.b", 1);
    }

    @Test
    public void testNextPosAtEndThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("one", true); // cursor at end
        try {
            // internal method nextPos is private; we trigger it via public next()
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testPrevPosAtStartThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("one"); // cursor at start (-1)
        try {
            it.previous();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testEmptyNameBehaviour() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getName().length());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.toString());
    }

    @Test
    public void testQuotedSegmentWithDelimiterInside() {
        // The dot inside quotes should NOT be treated as a delimiter
        NameIterator it = new NameIterator("\"a.b\".c");
        String first = it.getNextSegment();
        assertEquals("\"a.b\"", first);
        it.next(); // move after first segment
        String second = it.getNextSegment();
        assertEquals("c", second);
    }

    @Test
    public void testEscapedDelimiter() {
        // Backslash escapes the dot, making it part of the segment
        NameIterator it = new NameIterator("a\\.b.c");
        String first = it.getNextSegment();
        assertEquals("a\\.b", first);
        it.next();
        String second = it.getNextSegment();
        assertEquals("c", second);
    }

    @Test
    public void testBackslashEscapedQuoteInsideQuotedSegment() {
        NameIterator it = new NameIterator("\"a\\\"b\".end");
        String first = it.getNextSegment();
        assertEquals("\"a\\\"b\"", first);
        it.next();
        assertEquals("end", it.getNextSegment());
    }

    @Test
    public void testNextIntZeroAndNegative() {
        NameIterator it = new NameIterator("x.y");
        it.next(0); // should be a no‑op
        assertEquals(-1, it.getPosition());

        try {
            it.next(-1);
            fail("Expected IllegalArgumentException for negative segment count");
        } catch (IllegalArgumentException expected) {
            // JUnit 4's next(int) does not guard against negative numbers,
            // but the loop will simply not execute. We assert that position
            // stays unchanged.
            assertEquals(-1, it.getPosition());
        }
    }

    @Test
    public void testGetPreviousStartAtMiddle() {
        NameIterator it = new NameIterator("p.q.r");
        it.next(); // after "p"
        it.next(); // after "q"
        int start = it.getPreviousStart();
        // start of current segment "r" is index after second dot (5)
        assertEquals(5, start);
    }

    @Test
    public void testGetNextEndAtMiddle() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.next(); // after "alpha"
        int end = it.getNextEnd();
        // end of next segment "beta" is index of dot after beta (11)
        assertEquals(11, end);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. All tests compiled into a single JUnit‑4 test class                  */
    /* ---------------------------------------------------------------------- */
}
