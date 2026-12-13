package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NameIterator}.
 *
 * The tests are organised in three logical groups:
 *
 * 1. **Construction & basic cursor movement** – verifying constructors, {@code goToStart()},
 *    {@code goToEnd()}, {@code getPosition()}, {@code hasNext()}, {@code hasPrevious()},
 *    {@code next()}, {@code previous()} and the string representation {@code toString()}.
 *
 * 2. **Segment navigation & extraction** – exercising {@code getNextEnd()}, {@code getPreviousStart()},
 *    {@code getNextSegment()}, {@code getPreviousSegment()}, {@code getAllPreviousSegments()},
 *    {@code getAllPreviousSegmentsWith()}, {@code nextSegmentEquals(...)} and
 *    {@code previousSegmentEquals(...)} with normal, quoted and escaped segments.
 *
 * 3. **Edge‑case & error handling** – checking behaviour for null / overly long names,
 *    illegal cursor positions, empty strings and the expected {@link NoSuchElementException}
 *    when moving beyond the bounds.
 *
 * The test suite uses only the public API of {@code NameIterator} and the
 * helper methods that are package‑private (they are accessed indirectly via the public API).
 */
public class NameIteratorTest {

    /* ----------------------------------------------------------------------
     * 1. Public method list (extracted for reference)
     * ----------------------------------------------------------------------
     *
     * public NameIterator(String name)
     * public NameIterator(String name, boolean startAtEnd)
     * public NameIterator(String name, int pos)
     *
     * public void goToEnd()
     * public void goToStart()
     * public int getPosition()
     * public void goToEnd()
     * public void goToStart()
     * public int getPosition()
     * public int getPreviousStart()
     * public int getNextEnd()
     * public boolean nextSegmentEquals(String other)
     * public boolean nextSegmentEquals(String other, int offs, int len)
     * public String getNextSegment()
     * public StringBuilder getNextSegment(StringBuilder b)
     * public boolean previousSegmentEquals(String other)
     * public boolean previousSegmentEquals(String other, int offs, int len)
     * public String getPreviousSegment()
     * public String getAllPreviousSegments()
     * public String getAllPreviousSegmentsWith(String suffix)
     * public boolean hasNext()
     * public boolean hasPrevious()
     * public void next()
     * public void next(int segments)
     * public void previous()
     * public String getName()
     * public String toString()
     * public void appendTo(StringBuilder sb)
     */

    /* ----------------------------------------------------------------------
     * 1. Construction & basic cursor movement
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorStartsAtBeginning() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasPrevious() == false);
        assertTrue(it.hasNext());
        assertEquals("*a.b.c", it.toString());
    }

    @Test
    public void testConstructorStartAtEnd() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertEquals("a.b.c".length(), it.getPosition());
        assertTrue(it.hasNext() == false);
        assertTrue(it.hasPrevious());
        assertEquals("a.b.c*", it.toString());
    }

    @Test
    public void testConstructorWithExplicitPosition() {
        NameIterator it = new NameIterator("a.b.c", 1); // position at the dot after 'a'
        assertEquals(1, it.getPosition());
        assertEquals("a*.b.c", it.toString());
        // moving forward should land on the next delimiter (the dot after 'b')
        it.next();
        assertEquals(3, it.getPosition());
        assertEquals("a.b*.c", it.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsInvalidPositionNotOnDelimiter() {
        new NameIterator("a.b.c", 0); // position 0 is not a '.' and not start/end
    }

    @Test
    public void testGoToStartAndEnd() {
        NameIterator it = new NameIterator("x.y");
        it.goToEnd();
        assertEquals(3, it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void testNextAndPreviousMultipleSegments() {
        NameIterator it = new NameIterator("one.two.three");
        // start at -1
        it.next(); // moves to after first segment (position of first dot)
        assertEquals(3, it.getPosition()); // "one".length()
        it.next(); // after second segment
        assertEquals(7, it.getPosition()); // "one.two".length() + 1 dot
        it.previous(); // back to start of second segment
        assertEquals(4, it.getPosition()); // character after first dot
        it.previous(); // back to start of first segment
        assertEquals(0, it.getPosition());
    }

    @Test(expected = NoSuchElementException.class)
    public void testNextBeyondEndThrows() {
        NameIterator it = new NameIterator("single", true);
        it.next(); // already at end, should throw
    }

    @Test(expected = NoSuchElementException.class)
    public void testPreviousBeyondStartThrows() {
        NameIterator it = new NameIterator("single");
        it.previous(); // already at start, should throw
    }

    /* ----------------------------------------------------------------------
     * 2. Segment navigation & extraction
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetNextEndAndPreviousStartSimple() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(1, it.getNextEnd()); // after 'a' (dot at index 1)
        assertEquals(0, it.getPreviousStart()); // start of first segment (index 0)
        it.next(); // move to after first dot
        assertEquals(3, it.getNextEnd()); // after 'b'
        assertEquals(2, it.getPreviousStart()); // start of 'b'
    }

    @Test
    public void testGetNextSegmentSimple() {
        NameIterator it = new NameIterator("first.second.third");
        assertEquals("first", it.getNextSegment());
        it.next();
        assertEquals("second", it.getNextSegment());
        it.next();
        assertEquals("third", it.getNextSegment());
    }

    @Test
    public void testGetPreviousSegmentSimple() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        assertEquals("gamma", it.getPreviousSegment());
        it.previous();
        assertEquals("beta", it.getPreviousSegment());
        it.previous();
        assertEquals("alpha", it.getPreviousSegment());
    }

    @Test
    public void testQuotedSegmentContainsDot() {
        // The dot inside quotes is part of the segment, not a delimiter
        NameIterator it = new NameIterator("\"a.b\".c");
        assertEquals("a.b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testEscapedQuoteInsideQuotedSegment() {
        // \" inside a quoted segment should be treated as a literal quote
        NameIterator it = new NameIterator("\"a\\\"b\".c");
        assertEquals("a\"b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testEscapedBackslashOutsideQuotes() {
        // Backslash escapes the following character, turning it into a normal char
        NameIterator it = new NameIterator("a\\.b.c");
        // The escaped dot is not a delimiter
        assertEquals("a.b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void testNextSegmentEquals() {
        NameIterator it = new NameIterator("foo.bar.baz");
        assertTrue(it.nextSegmentEquals("foo"));
        it.next();
        assertTrue(it.nextSegmentEquals("bar"));
        it.next();
        assertTrue(it.nextSegmentEquals("baz"));
    }

    @Test
    public void testNextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("abc.def.ghi");
        String src = "xxabcxxdefxxghi";
        assertTrue(it.nextSegmentEquals(src, 2, 3)); // "abc"
        it.next();
        assertTrue(it.nextSegmentEquals(src, 8, 3)); // "def"
        it.next();
        assertTrue(it.nextSegmentEquals(src, 14, 3)); // "ghi"
    }

    @Test
    public void testPreviousSegmentEquals() {
        NameIterator it = new NameIterator("one.two.three", true);
        assertTrue(it.previousSegmentEquals("three"));
        it.previous();
        assertTrue(it.previousSegmentEquals("two"));
        it.previous();
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void testPreviousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("a.b.c", true);
        String src = "xyzabcz";
        assertTrue(it.previousSegmentEquals(src, 3, 1)); // "c"
        it.previous();
        assertTrue(it.previousSegmentEquals(src, 1, 1)); // "b"
        it.previous();
        assertTrue(it.previousSegmentEquals(src, 0, 1)); // "a"
    }

    @Test
    public void testGetAllPreviousSegments() {
        NameIterator it = new NameIterator("part1.part2.part3");
        // initially at start
        assertEquals("", it.getAllPreviousSegments());

        it.next(); // after first segment
        assertEquals("part1", it.getAllPreviousSegments());

        it.next(); // after second segment
        assertEquals("part1.part2", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffix() {
        NameIterator it = new NameIterator("x.y.z");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix")); // at start

        it.next(); // after 'x'
        assertEquals("x.suffix", it.getAllPreviousSegmentsWith("suffix"));

        it.next(); // after 'y'
        assertEquals("x.y.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void testAppendTo() {
        NameIterator it = new NameIterator("first.second");
        it.next(); // after first
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-first", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case & error handling
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooLongName() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test
    public void testEmptyStringBehaviour() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getPosition()); // name.length() == 0, init is start? actually constructor sets pos=-1, but empty string length is 0, startAtEnd false gives -1
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getNextSegment());
        assertEquals("", it.getPreviousSegment());
        assertEquals("", it.getAllPreviousSegmentsWith("suffix"));
        assertEquals("*", it.toString()); // pos == -1 -> "*"+name (empty)
    }

    @Test
    public void testToStringVariousPositions() {
        NameIterator it = new NameIterator("a.b");
        assertEquals("*a.b", it.toString());

        it.next(); // after first segment (position of dot)
        assertEquals("a*.b", it.toString());

        it.next(); // after second segment (end)
        assertEquals("a.b*", it.toString());
    }

    @Test
    public void testHasNextHasPreviousOnBoundaries() {
        NameIterator it = new NameIterator("segment");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to end
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void testNextWithSegmentsCount() {
        NameIterator it = new NameIterator("one.two.three.four");
        it.next(2);
        assertEquals(7, it.getPosition()); // after "one.two"
        it.next(2);
        assertEquals(15, it.getPosition()); // after "three.four" == end
        assertFalse(it.hasNext());
    }

    @Test
    public void testComplexMixedEscapesAndQuotes() {
        // Segment:  "\"a\\.b\".c\\..d"
        // Interpretation:
        //   1st segment = a\.b   (quotes keep the dot, backslash escapes backslash)
        //   2nd segment = c\.    (escaped dot, not a delimiter)
        //   3rd segment = d
        NameIterator it = new NameIterator("\"a\\\\.b\".c\\\\..d");
        assertEquals("a\\.b", it.getNextSegment());
        it.next();
        assertEquals("c\\.", it.getNextSegment());
        it.next();
        assertEquals("d", it.getNextSegment());
    }

    @Test
    public void testPrevPosHandlesEscapedDelimiter() {
        NameIterator it = new NameIterator("a\\.b.c");
        // Move to after 'c'
        it.goToEnd();
        // previous segment should be "c"
        assertEquals("c", it.getPreviousSegment());
        // previous again should give "a.b"
        it.previous();
        assertEquals("a.b", it.getPreviousSegment());
    }
}
