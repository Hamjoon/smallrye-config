package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive unit tests for {@link NameIterator}.
 */
public class NameIteratorTest {

    // ----------------------------------------------------------------------
    // Constructor validation tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorRejectsNullName() {
        try {
            new NameIterator(null);
            fail("Expected NullPointerException for null name");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Expected – the Assert.checkNotNullParam throws NPE (or IllegalArgumentException in older versions)
        }
    }

    @Test
    public void testConstructorRejectsTooLongName() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        try {
            new NameIterator(tooLong);
            fail("Expected IllegalArgumentException for name longer than MAX_LENGTH");
        } catch (IllegalArgumentException e) {
            assertEquals("Name is too long", e.getMessage());
        }
    }

    @Test
    public void testConstructorRejectsInvalidPosNotAtDelimiter() {
        String name = "foo.bar";
        // Position 1 is not a '.' and not -1 or length
        try {
            new NameIterator(name, 1);
            fail("Expected IllegalArgumentException for position not at delimiter");
        } catch (IllegalArgumentException e) {
            assertEquals("Position is not located at a delimiter", e.getMessage());
        }
    }

    @Test
    public void testConstructorAcceptsValidDelimiterPos() {
        // Position 3 points to '.' in "foo.bar"
        NameIterator it = new NameIterator("foo.bar", 3);
        assertEquals(3, it.getPosition());
    }

    @Test
    public void testConstructorRejectsPosOutOfRange() {
        try {
            new NameIterator("abc", -2);
            fail("Expected IllegalArgumentException for pos < -1");
        } catch (IllegalArgumentException ignored) {
        }
        try {
            new NameIterator("abc", 4);
            fail("Expected IllegalArgumentException for pos > length");
        } catch (IllegalArgumentException ignored) {
        }
    }

    // ----------------------------------------------------------------------
    // Basic navigation (goToStart / goToEnd / hasNext / hasPrevious)
    // ----------------------------------------------------------------------
    @Test
    public void testGoToStartAndEnd() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasPrevious() == false);
        assertTrue(it.hasNext());

        it.goToEnd();
        assertEquals("one.two.three".length(), it.getPosition());
        assertTrue(it.hasNext() == false);
        assertTrue(it.hasPrevious());
    }

    // ----------------------------------------------------------------------
    // getNextEnd / getPreviousStart – basic segment boundaries
    // ----------------------------------------------------------------------
    @Test
    public void testGetNextEndSimple() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // cursor at start (-1)
        assertEquals(5, it.getNextEnd()); // after "alpha"
        it.next(); // move to after first segment
        assertEquals(11, it.getNextEnd()); // after "beta"
    }

    @Test
    public void testGetPreviousStartSimple() {
        NameIterator it = new NameIterator("alpha.beta.gamma", "alpha.beta.gamma".length());
        // cursor at end
        assertEquals(11, it.getPreviousStart()); // start of "gamma"
        it.previous(); // move to start of "gamma"
        assertEquals(5, it.getPreviousStart()); // start of "beta"
    }

    // ----------------------------------------------------------------------
    // Quoted segment handling – '.' inside quotes is not a delimiter
    // ----------------------------------------------------------------------
    @Test
    public void testQuotedSegmentIsSingle() {
        String name = "\"foo.bar\".baz";
        NameIterator it = new NameIterator(name);
        // First segment should be foo.bar (including the dot)
        assertEquals(9, it.getNextEnd()); // position after closing quote
        assertTrue(it.nextSegmentEquals("foo.bar"));
        assertEquals("foo.bar", it.getNextSegment());

        // Move to next segment and verify it is "baz"
        it.next();
        assertEquals("baz", it.getNextSegment());
    }

    @Test
    public void testEscapedDotIsNotDelimiter() {
        String name = "foo\\.bar.baz"; // the backslash escapes the dot
        NameIterator it = new NameIterator(name);
        // First segment should be "foo.bar" (backslash removed by iterator logic)
        assertEquals(9, it.getNextEnd()); // after escaped dot segment
        assertTrue(it.nextSegmentEquals("foo.bar"));
        assertEquals("foo.bar", it.getNextSegment());

        // Next segment is "baz"
        it.next();
        assertEquals("baz", it.getNextSegment());
    }

    // ----------------------------------------------------------------------
    // nextSegmentEquals / previousSegmentEquals with offsets and lengths
    // ----------------------------------------------------------------------
    @Test
    public void testNextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("segment1.segment2");
        // Compare only "segment1" part of a larger string
        String other = "xxxxsegment1yyyy";
        assertTrue(it.nextSegmentEquals(other, 4, 8)); // "segment1"
        // Wrong length – should be false
        assertFalse(it.nextSegmentEquals(other, 4, 7));
    }

    @Test
    public void testPreviousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("segA.segB.segC", true); // start at end
        // Position at end, previous segment is "segC"
        it.previous(); // now cursor at start of segC
        String other = "abcsegCdef";
        assertTrue(it.previousSegmentEquals(other, 3, 4)); // "segC"
        // Mismatch length
        assertFalse(it.previousSegmentEquals(other, 3, 3));
    }

    // ----------------------------------------------------------------------
    // getPreviousSegment and getAllPreviousSegments / With suffix
    // ----------------------------------------------------------------------
    @Test
    public void testGetPreviousSegmentAndAllPrevious() {
        NameIterator it = new NameIterator("first.second.third");
        // Move cursor after "second"
        it.next(); // after first
        it.next(); // after second
        assertEquals("second", it.getPreviousSegment());
        assertEquals("first.second", it.getAllPreviousSegments());
        assertEquals("first.second.extra", it.getAllPreviousSegmentsWith("extra"));
    }

    @Test
    public void testGetAllPreviousSegmentsAtStartAndEnd() {
        NameIterator itStart = new NameIterator("a.b.c");
        assertEquals("", itStart.getAllPreviousSegments());
        assertEquals("suffix", itStart.getAllPreviousSegmentsWith("suffix"));

        NameIterator itEnd = new NameIterator("a.b.c");
        itEnd.goToEnd();
        assertEquals("a.b.c", itEnd.getAllPreviousSegments());
        assertEquals("a.b.c.suffix", itEnd.getAllPreviousSegmentsWith("suffix"));
    }

    // ----------------------------------------------------------------------
    // hasNext / hasPrevious semantics
    // ----------------------------------------------------------------------
    @Test
    public void testHasNextAndHasPrevious() {
        NameIterator it = new NameIterator("x");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to end
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    // ----------------------------------------------------------------------
    // next() and previous() state changes
    // ----------------------------------------------------------------------
    @Test
    public void testNextAndPreviousUpdatePosition() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        assertEquals(3, it.getPosition());

        it.next(); // after "two"
        assertEquals(7, it.getPosition());

        it.previous(); // back to start of "two"
        assertEquals(4, it.getPosition()); // start index of "two"
    }

    // ----------------------------------------------------------------------
    // toString representation
    // ----------------------------------------------------------------------
    @Test
    public void testToStringAtVariousPositions() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("*a.b.c", it.toString()); // start

        it.next(); // after "a"
        assertEquals("a*b.c", it.toString());

        it.next(); // after "b"
        assertEquals("a.b*c", it.toString());

        it.goToEnd();
        assertEquals("a.b.c*", it.toString());
    }

    // ----------------------------------------------------------------------
    // appendTo appends all previous segments correctly
    // ----------------------------------------------------------------------
    @Test
    public void testAppendTo() {
        NameIterator it = new NameIterator("p.q.r");
        it.next(); // after "p"
        it.next(); // after "q"
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-p.q", sb.toString());
    }

    // ----------------------------------------------------------------------
    // Edge cases for nextPos / prevPos NoSuchElementException
    // ----------------------------------------------------------------------
    @Test
    public void testNextPosThrowsAtEnd() {
        NameIterator it = new NameIterator("single");
        it.goToEnd();
        try {
            // Directly invoke private nextPos via reflection to ensure exception
            java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("nextPos", int.class);
            m.setAccessible(true);
            int cookie = (int) m.invoke(it, it.initIteration());
            fail("Expected NoSuchElementException");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertTrue(cause instanceof NoSuchElementException);
        }
    }

    @Test
    public void testPrevPosThrowsAtStart() {
        NameIterator it = new NameIterator("single");
        it.goToStart();
        try {
            java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("prevPos", int.class);
            m.setAccessible(true);
            int cookie = (int) m.invoke(it, it.initIteration());
            fail("Expected NoSuchElementException");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertTrue(cause instanceof NoSuchElementException);
        }
    }

    // ----------------------------------------------------------------------
    // getName returns the original name
    // ----------------------------------------------------------------------
    @Test
    public void testGetName() {
        String name = "my.config.key";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }
}
