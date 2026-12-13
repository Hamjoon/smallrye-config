package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NameIteratorTest {

    // ------------------------------------------------------------------------
    // Constructor validation
    // ------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void constructorShouldRejectNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectTooLongName() {
        // Create a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectInvalidPosNotDelimiter() {
        new NameIterator("abc.def", 2); // position 2 is 'c', not a '.'
    }

    @Test
    public void constructorAcceptsDelimiterPositions() {
        NameIterator it = new NameIterator("abc.def", 3); // position at '.'
        assertEquals(3, it.getPosition());
    }

    @Test
    public void constructorAcceptsStartAndEndPositions() {
        NameIterator start = new NameIterator("foo", -1);
        assertEquals(-1, start.getPosition());

        NameIterator end = new NameIterator("foo", 3);
        assertEquals(3, end.getPosition());
    }

    @Test
    public void startAtEndFlagPositionsCursorAtEnd() {
        NameIterator it = new NameIterator("alpha.beta", true);
        assertEquals("alpha.beta".length(), it.getPosition());
        assertTrue(it.hasPrevious());
        assertFalse(it.hasNext());
    }

    @Test
    public void defaultConstructorStartsBeforeFirstChar() {
        NameIterator it = new NameIterator("xyz");
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    // ------------------------------------------------------------------------
    // Basic navigation (hasNext/hasPrevious, next, previous)
    // ------------------------------------------------------------------------

    @Test
    public void navigationAcrossSimpleSegments() {
        NameIterator it = new NameIterator("one.two.three");
        // initial state
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // first next() moves to first delimiter (position of first '.')
        it.next();
        assertEquals(3, it.getPosition()); // "one".length()
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        // second next() moves to second delimiter
        it.next();
        assertEquals(7, it.getPosition()); // "one.two".length()
        assertTrue(it.hasNext());

        // third next() moves to end (position == length)
        it.next();
        assertEquals("one.two.three".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // previous() should step back to start of previous segment
        it.previous();
        assertEquals(7, it.getPosition()); // back to second delimiter
        it.previous();
        assertEquals(3, it.getPosition()); // back to first delimiter
        it.previous();
        assertEquals(-1, it.getPosition()); // back to start
    }

    @Test
    public void nextWithMultipleSegments() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(2); // skip two delimiters
        assertEquals(3, it.getPosition()); // after "a.b"
        it.next(1);
        assertEquals(5, it.getPosition()); // after "a.b.c"
    }

    // ------------------------------------------------------------------------
    // Segment extraction and equality (including quoting and escaping)
    // ------------------------------------------------------------------------

    @Test
    public void getNextSegmentSimple() {
        NameIterator it = new NameIterator("first.second");
        assertEquals("first", it.getNextSegment());
        it.next(); // move cursor to after first delimiter
        assertEquals("second", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentSimple() {
        NameIterator it = new NameIterator("one.two.three", true); // start at end
        it.previous(); // now at last delimiter
        assertEquals("three", it.getPreviousSegment());
        it.previous();
        assertEquals("two", it.getPreviousSegment());
        it.previous();
        assertEquals("one", it.getPreviousSegment());
    }

    @Test
    public void nextSegmentEqualsHandlesQuotesAndEscapes() {
        // name contains a quoted segment with an escaped dot
        NameIterator it = new NameIterator("alpha.\"beta\\.gamma\".delta");

        // first segment "alpha"
        assertTrue(it.nextSegmentEquals("alpha"));
        it.next(); // move to delimiter after "alpha"

        // second segment should be "\"beta\\.gamma\""
        assertTrue(it.nextSegmentEquals("\"beta\\.gamma\""));
        // also test with offset/len overload
        assertTrue(it.nextSegmentEquals("\"beta\\.gamma\"", 0, "\"beta\\.gamma\"".length()));

        it.next(); // move to delimiter after quoted segment

        // third segment "delta"
        assertTrue(it.nextSegmentEquals("delta"));
    }

    @Test
    public void previousSegmentEqualsHandlesQuotesAndEscapes() {
        // name: start at end, contains quoted segment with escaped quote
        NameIterator it = new NameIterator("one.\"b\\\"c\".three", true);

        // Move back to the quoted segment
        it.previous(); // after last delimiter (position before "three")
        it.previous(); // now at quoted segment delimiter
        assertTrue(it.previousSegmentEquals("\"b\\\"c\""));
        // also test overload with offset/len
        assertTrue(it.previousSegmentEquals("\"b\\\"c\"", 0, "\"b\\\"c\"".length()));

        // Move back to first segment
        it.previous();
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void getAllPreviousSegmentsAndWithSuffix() {
        NameIterator it = new NameIterator("part1.part2.part3");
        // Move cursor after first delimiter
        it.next();
        assertEquals("part1", it.getAllPreviousSegments());
        assertEquals("part1.suffix", it.getAllPreviousSegmentsWith("suffix"));

        // Move to end
        it.next(2);
        assertEquals("part1.part2.part3", it.getAllPreviousSegments());
        assertEquals("part1.part2.part3.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    // ------------------------------------------------------------------------
    // toString representation
    // ------------------------------------------------------------------------

    @Test
    public void toStringShowsCursorPosition() {
        NameIterator itStart = new NameIterator("a.b");
        assertEquals("*a.b", itStart.toString());

        itStart.next(); // cursor at first delimiter (position 1)
        assertEquals("a* b".replace(" ", ""), itStart.toString()); // "a*b"

        itStart.next(); // cursor at end
        assertEquals("a.b*", itStart.toString());
    }

    // ------------------------------------------------------------------------
    // Append to StringBuilder
    // ------------------------------------------------------------------------

    @Test
    public void appendToAppendsPreviousSegmentsOnly() {
        NameIterator it = new NameIterator("x.y.z");
        it.next(); // cursor after first delimiter
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-x", sb.toString());
    }

    // ------------------------------------------------------------------------
    // Edge cases for delimiters at start/end and empty strings
    // ------------------------------------------------------------------------

    @Test
    public void emptyNameBehavesCorrectly() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getPosition()); // length == 0, so pos == length
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("*", it.toString()); // name is empty, cursor at end => "*"
    }

    @Test
    public void nameWithLeadingAndTrailingDots() {
        NameIterator it = new NameIterator(".start.middle.end.");
        // Initial position -1, first next() should land on first '.' (position 0)
        it.next();
        assertEquals(0, it.getPosition());
        assertEquals("", it.getNextSegment()); // segment before first dot is empty

        // Move to second delimiter
        it.next();
        assertEquals(6, it.getPosition()); // after "start"
        assertEquals("middle", it.getNextSegment());

        // Move to last delimiter
        it.next();
        assertEquals(12, it.getPosition()); // after "end"
        assertEquals("", it.getNextSegment()); // empty segment after trailing dot
    }

    // ------------------------------------------------------------------------
    // Invalid operations (NoSuchElementException)
    // ------------------------------------------------------------------------

    @Test(expected = NoSuchElementException.class)
    public void prevPosAtStartThrows() {
        NameIterator it = new NameIterator("solo");
        // iterator is at start (-1). Calling previous() should eventually call prevPos and throw.
        it.previous();
    }

    @Test(expected = NoSuchElementException.class)
    public void nextPosAtEndThrows() {
        NameIterator it = new NameIterator("solo", true); // at end
        it.next(); // should try to move beyond end and throw NoSuchElementException
    }

    // ------------------------------------------------------------------------
    // getPosition / getState internal logic indirectly via public API
    // ------------------------------------------------------------------------

    @Test
    public void getPreviousStartAndNextEndMatchExpectedIndices() {
        NameIterator it = new NameIterator("ab.cd.ef");
        // At start
        assertEquals(0, it.getNextEnd()); // first delimiter at index 2
        it.next(); // move to that delimiter
        assertEquals(3, it.getNextEnd()); // next delimiter at index 5
        // move to after second delimiter
        it.next();
        assertEquals(6, it.getNextEnd()); // end of string

        // Now test getPreviousStart from end position
        it.goToEnd();
        assertEquals(6, it.getPreviousStart()); // start index of last segment
        it.previous();
        assertEquals(3, it.getPreviousStart()); // start index of second segment
    }
}
