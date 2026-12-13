package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NameIterator}.
 *
 * The test class follows the requested steps:
 * <ul>
 *   <li>List of public methods with signatures.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Identification of edge‑cases and exception scenarios.</li>
 *   <li>Targeted tests for those edge‑cases.</li>
 * </ul>
 */
public class NameIteratorTest {

    /* ----------------------------------------------------------------------
     * 1. Public method signatures (extracted from NameIterator)
     * ---------------------------------------------------------------------- */
    //  public NameIterator(String name)
    //  public NameIterator(String name, boolean startAtEnd)
    //  public NameIterator(String name, int pos)
    //  public void goToEnd()
    //  public void goToStart()
    //  public int getPosition()
    //  public int getPreviousStart()
    //  public int getNextEnd()
    //  public boolean nextSegmentEquals(String other)
    //  public boolean nextSegmentEquals(String other, int offs, int len)
    //  public String getNextSegment()
    //  public StringBuilder getNextSegment(StringBuilder b)
    //  public boolean previousSegmentEquals(String other)
    //  public boolean previousSegmentEquals(String other, int offs, int len)
    //  public String getPreviousSegment()
    //  public String getAllPreviousSegments()
    //  public String getAllPreviousSegmentsWith(String suffix)
    //  public boolean hasNext()
    //  public boolean hasPrevious()
    //  public void next()
    //  public void previous()
    //  public String getName()
    //  public String toString()
    //  public void appendTo(StringBuilder sb)

    /* ----------------------------------------------------------------------
     * 2. Basic functional tests for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorSimple() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(-1, it.getPosition());
        assertEquals("a.b.c", it.getName());
    }

    @Test
    public void testConstructorStartAtEnd() {
        NameIterator it = new NameIterator("x.y", true);
        assertEquals("x.y".length(), it.getPosition());
    }

    @Test
    public void testConstructorWithPosAtDelimiter() {
        NameIterator it = new NameIterator("foo.bar", 3); // position of '.'
        assertEquals(3, it.getPosition());
    }

    @Test
    public void testGoToEndAndStart() {
        NameIterator it = new NameIterator("abc");
        it.goToEnd();
        assertEquals(3, it.getPosition());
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
    }

    @Test
    public void testNextAndPreviousMovement() {
        NameIterator it = new NameIterator("one.two.three");
        // start at -1
        it.next(); // should move to end of first segment (position of '.')
        assertEquals(3, it.getPosition()); // "one".length() == 3
        it.next(); // move to second delimiter
        assertEquals(7, it.getPosition()); // "one.two".length() == 7
        it.previous(); // go back to start of "two"
        assertEquals(4, it.getPosition()); // position after first '.' (index 4)
    }

    @Test
    public void testGetNextEndAndPreviousStart() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(1, it.getNextEnd()); // first delimiter at index 1
        it.goToEnd(); // pos = 5
        assertEquals(5, it.getPreviousStart()); // after last delimiter (index of last '.' is 3, start = 4)
    }

    @Test
    public void testNextSegmentEqualsSimple() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo"));
        it.next(); // move cursor after first segment
        assertTrue(it.nextSegmentEquals("bar"));
        assertFalse(it.nextSegmentEquals("baz"));
    }

    @Test
    public void testNextSegmentEqualsWithOffset() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue(it.nextSegmentEquals("alphabeta", 0, 5)); // compare "alpha"
        it.next();
        assertTrue(it.nextSegmentEquals("betagamma", 0, 4)); // compare "beta"
    }

    @Test
    public void testGetNextSegment() {
        NameIterator it = new NameIterator("first.second");
        assertEquals("first", it.getNextSegment());
        it.next(); // skip first segment
        assertEquals("second", it.getNextSegment());
    }

    @Test
    public void testGetNextSegmentWithBuilder() {
        NameIterator it = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("prefix-");
        it.getNextSegment(sb);
        assertEquals("prefix-a", sb.toString());
    }

    @Test
    public void testPreviousSegmentEqualsSimple() {
        NameIterator it = new NameIterator("x.y.z");
        it.goToEnd(); // cursor after last char
        assertTrue(it.previousSegmentEquals("z"));
        it.previous(); // move before "z"
        assertTrue(it.previousSegmentEquals("y"));
        assertFalse(it.previousSegmentEquals("x"));
    }

    @Test
    public void testPreviousSegmentEqualsWithOffset() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("three", 0, 5));
        it.previous();
        assertTrue(it.previousSegmentEquals("two", 0, 3));
    }

    @Test
    public void testGetPreviousSegment() {
        NameIterator it = new NameIterator("first.second");
        it.goToEnd();
        assertEquals("second", it.getPreviousSegment());
        it.previous(); // now before "second"
        assertEquals("first", it.getPreviousSegment());
    }

    @Test
    public void testGetAllPreviousSegments() {
        NameIterator it = new NameIterator("p.q.r");
        it.next(); // after "p"
        it.next(); // after "q"
        assertEquals("p.q", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffix() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // after "a"
        String result = it.getAllPreviousSegmentsWith("suffix");
        assertEquals("a.suffix", result);
        it.goToStart();
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void testToStringRepresentations() {
        NameIterator it = new NameIterator("abc.def");
        assertEquals("*abc.def", it.toString()); // at start
        it.next(); // cursor after first segment (position 3)
        assertEquals("abc*.def", it.toString()); // middle
        it.goToEnd();
        assertEquals("abc.def*", it.toString()); // at end
    }

    @Test
    public void testAppendTo() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        StringBuilder sb = new StringBuilder();
        it.appendTo(sb);
        assertEquals("one", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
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
    public void testConstructorInvalidPosTooSmall() {
        new NameIterator("test", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPosTooLarge() {
        new NameIterator("test", 5); // length is 4
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorPosNotOnDelimiter() {
        new NameIterator("ab.cd", 1); // position 1 is 'b', not '.'
    }

    @Test(expected = NoSuchElementException.class)
    public void testNextPosBeyondEndThrows() {
        NameIterator it = new NameIterator("x");
        // iterator is at start (-1); after one next() we are at end (pos = 1)
        it.next(); // moves to end
        // internal call to nextPos on end should throw; we invoke next() again
        it.next(); // should throw NoSuchElementException
    }

    @Test(expected = NoSuchElementException.class)
    public void testPrevPosBeforeStartThrows() {
        NameIterator it = new NameIterator("y");
        // already at start (-1)
        it.previous(); // should throw
    }

    @Test
    public void testNextSegmentEqualsEmptySegment() {
        // Name consisting of leading delimiter -> first segment is empty
        NameIterator it = new NameIterator(".abc");
        assertTrue(it.nextSegmentEquals("")); // empty segment before first dot
        it.next(); // move after first delimiter
        assertTrue(it.nextSegmentEquals("abc"));
    }

    @Test
    public void testPreviousSegmentEqualsEmptySegment() {
        // Name ending with delimiter -> last segment is empty
        NameIterator it = new NameIterator("xyz.");
        it.goToEnd(); // after final '.'
        assertTrue(it.previousSegmentEquals("")); // empty segment after last dot
        it.previous(); // before the empty segment (position of '.')
        assertTrue(it.previousSegmentEquals("xyz"));
    }

    @Test
    public void testQuotedSegmentHandling() {
        // Segment contains a dot inside quotes, which must be treated as part of the segment
        NameIterator it = new NameIterator("\"a.b\".c");
        assertEquals("a.b", it.getNextSegment());
        it.next(); // move after first segment delimiter
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testEscapedDelimiterHandling() {
        // Backslash escapes a dot, so the dot is not a delimiter
        NameIterator it = new NameIterator("foo\\.bar.baz");
        assertEquals("foo.bar", it.getNextSegment()); // escaped dot becomes literal '.'
        it.next();
        assertEquals("baz", it.getNextSegment());
    }

    @Test
    public void testComplexMixedQuotesAndEscapes() {
        // Mixed quoting and escaping: "\"a\\.b\".c"
        NameIterator it = new NameIterator("\"a\\\\.b\".c");
        // Inside quotes: a\.b (backslash escaped, then literal dot)
        assertEquals("a\\.b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testHasNextAndHasPreviousAtBoundaries() {
        NameIterator it = new NameIterator("single");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void testGetAllPreviousSegmentsWhenAtStart() {
        NameIterator it = new NameIterator("alpha.beta");
        assertEquals("", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithWhenAtStart() {
        NameIterator it = new NameIterator("alpha.beta");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void testToStringWhenCursorInMiddleOfQuotedSegment() {
        NameIterator it = new NameIterator("\"ab.c\"");
        // cursor after opening quote
        it.next(); // moves to 'a' (position 1)
        assertEquals("\"*ab.c\"", it.toString()); // star after opening quote
    }
}
