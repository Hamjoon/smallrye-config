package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit 4 test suite for {@link NameIterator}.
 *
 * The tests are organised in the order suggested by the “three‑expert” exercise:
 *
 * 1.  Extraction of the public API.
 * 2.  Basic functionality tests for each public method.
 * 3.  Identification of edge‑cases / exceptional situations.
 * 4.  Tests that target those edge‑cases.
 * 5.  A single merged test class.
 */
public class NameIteratorTest {

    /* ----------------------------------------------------------------------
     *  1. Public API extraction (for documentation / sanity‑check)
     * ---------------------------------------------------------------------- */
    // Constructors
    //   NameIterator(String name)
    //   NameIterator(String name, boolean startAtEnd)
    //   NameIterator(String name, int pos)

    // Navigation / cursor
    //   void goToEnd()
    //   void goToStart()
    //   int getPosition()
    //   boolean hasNext()
    //   boolean hasPrevious()
    //   void next()
    //   void previous()

    // Segment helpers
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

    // Misc
    //   String getName()
    //   String toString()
    //   void appendTo(StringBuilder sb)

    /* ----------------------------------------------------------------------
     *  2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorSimple() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void testConstructorStartAtEnd() {
        NameIterator it = new NameIterator("a.b", true);
        assertEquals("a.b".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void testGoToStartAndEnd() {
        NameIterator it = new NameIterator("x.y");
        it.goToEnd();
        assertEquals(3, it.getPosition()); // length = 3
        assertFalse(it.hasNext());

        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
    }

    @Test
    public void testHasNextHasPrevious() {
        NameIterator it = new NameIterator("segment");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to end of first (and only) segment
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void testNextAndPreviousSimple() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // moves cursor to after first segment
        assertEquals(1, it.getPosition()); // position of the '.' delimiter
        assertEquals("b", it.getNextSegment()); // next segment after cursor

        it.previous(); // should go back to the start of "b"
        assertEquals(0, it.getPosition()); // start of "b" (the '.' before it)
        assertEquals("a", it.getPreviousSegment()); // previous segment
    }

    @Test
    public void testGetNextEndAndPreviousStart() {
        NameIterator it = new NameIterator("one.two.three");
        // cursor at start (-1)
        assertEquals(3, it.getNextEnd()); // after "one"
        assertEquals(0, it.getPreviousStart()); // start of first segment (still -1 -> returns 0 after +1)
    }

    @Test
    public void testNextSegmentEquals() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue(it.nextSegmentEquals("alpha"));
        assertTrue(it.nextSegmentEquals("beta", 0, 4));
        assertFalse(it.nextSegmentEquals("delta"));
    }

    @Test
    public void testPreviousSegmentEquals() {
        NameIterator it = new NameIterator("first.second.third");
        it.goToEnd(); // cursor at end
        assertTrue(it.previousSegmentEquals("third"));
        it.previous(); // move to start of "third"
        assertTrue(it.previousSegmentEquals("second"));
        assertFalse(it.previousSegmentEquals("first"));
    }

    @Test
    public void testGetNextSegmentAndBuilder() {
        NameIterator it = new NameIterator("x.yz");
        String seg = it.getNextSegment();
        assertEquals("x", seg);

        StringBuilder sb = new StringBuilder();
        it.getNextSegment(sb);
        assertEquals("yz", sb.toString());
    }

    @Test
    public void testGetPreviousSegment() {
        NameIterator it = new NameIterator("p.q.r");
        it.goToEnd(); // after last segment
        assertEquals("r", it.getPreviousSegment());
        it.previous(); // move to start of "r"
        assertEquals("q", it.getPreviousSegment());
    }

    @Test
    public void testGetAllPreviousSegments() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // after "a"
        assertEquals("a", it.getAllPreviousSegments());

        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWith() {
        NameIterator it = new NameIterator("foo.bar");
        it.next(); // after "foo"
        assertEquals("foo.suffix", it.getAllPreviousSegmentsWith("suffix"));
        it.goToStart();
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void testToStringRepresentations() {
        NameIterator it = new NameIterator("ab.cd");
        assertEquals("*ab.cd", it.toString()); // at start

        it.next(); // after "ab"
        assertEquals("ab*cd", it.toString()); // middle

        it.goToEnd();
        assertEquals("ab.cd*", it.toString()); // at end
    }

    @Test
    public void testAppendTo() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-one", sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  3. Edge‑case & exception identification
     * ---------------------------------------------------------------------- */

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
    public void testConstructorInvalidPosNotDelimiter() {
        // Position 1 points to 'b' which is not a '.' delimiter
        new NameIterator("ab.c", 1);
    }

    @Test(expected = NoSuchElementException.class)
    public void testNextPosAtEndThrows() {
        NameIterator it = new NameIterator("single");
        it.goToEnd(); // cursor at end
        // internal call via public next()
        it.next(); // should attempt to move beyond end and throw
    }

    @Test(expected = NoSuchElementException.class)
    public void testPrevPosAtStartThrows() {
        NameIterator it = new NameIterator("single");
        it.goToStart(); // cursor at -1
        it.previous(); // should throw
    }

    /* ----------------------------------------------------------------------
     *  4. Tests for identified edge‑cases (quotes & escaped delimiters)
     * ---------------------------------------------------------------------- */

    @Test
    public void testQuotedSegmentContainsDot() {
        // The dot inside quotes must NOT be treated as a delimiter.
        NameIterator it = new NameIterator("\"a.b\".c");
        // First segment should be the quoted string including the quotes.
        assertEquals("\"a.b\"", it.getNextSegment());

        // After moving past the quoted segment we should be positioned on the '.' delimiter
        it.next(); // move cursor to after first segment
        assertEquals(5, it.getPosition()); // position of the '.' after the quoted part

        // Next segment is "c"
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testEscapedDotIsPartOfSegment() {
        // Backslash escapes the dot, so the dot is part of the first segment.
        NameIterator it = new NameIterator("a\\.b.c");
        assertEquals("a\\.b", it.getNextSegment());

        // Verify that the iterator correctly finds the next delimiter after the escaped part.
        it.next(); // move cursor to after first segment
        assertEquals(5, it.getPosition()); // position of the '.' between segments

        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testComplexMixedQuotesAndEscapes() {
        // Mixed example: quoted part with escaped quote and escaped dot.
        NameIterator it = new NameIterator("\"a\\\".b\".c.d\\..e");
        // Segment 1: "\"a\\\".b\""
        assertEquals("\"a\\\".b\"", it.getNextSegment());

        it.next(); // move after first segment delimiter
        assertEquals("c", it.getNextSegment());

        it.next(); // after "c"
        assertEquals("d\\.", it.getNextSegment()); // escaped dot is part of segment

        it.next(); // after "d\\."
        assertEquals("e", it.getNextSegment());
    }

    /* ----------------------------------------------------------------------
     *  5. Merged test file – already presented above.
     * ---------------------------------------------------------------------- */
}
