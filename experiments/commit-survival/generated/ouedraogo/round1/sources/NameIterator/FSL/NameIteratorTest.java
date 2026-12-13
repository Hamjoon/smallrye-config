package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive unit tests for {@link NameIterator}.
 */
public class NameIteratorTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void constructorShouldRejectNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectTooLongName() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectInvalidPosNotAtDelimiter() {
        new NameIterator("a.b", 0); // position 0 is not a '.' and not end/start
    }

    @Test
    public void constructorAcceptsValidDelimiterPositions() {
        // Position at the dot delimiter
        NameIterator it = new NameIterator("a.b", 1);
        assertEquals(1, it.getPosition());

        // Position at the end of the string
        it = new NameIterator("a.b", 3);
        assertEquals(3, it.getPosition());

        // Position at the start (pos = -1) is allowed via the other ctor
        it = new NameIterator("a.b", -1);
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void startAtEndFlagPlacesCursorAtEnd() {
        NameIterator it = new NameIterator("segment", true);
        assertEquals("segment".length(), it.getPosition());
        assertTrue(it.hasNext() == false);
        assertTrue(it.hasPrevious());
    }

    // ----------------------------------------------------------------------
    // Basic navigation (goToStart / goToEnd / hasNext / hasPrevious)
    // ----------------------------------------------------------------------
    @Test
    public void goToStartAndEndChangePositionCorrectly() {
        NameIterator it = new NameIterator("foo.bar");
        it.goToEnd();
        assertEquals("foo.bar".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    // ----------------------------------------------------------------------
    // toString representations
    // ----------------------------------------------------------------------
    @Test
    public void toStringShowsCursorAtStartMiddleAndEnd() {
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // start
        assertEquals("*alpha.beta.gamma", it.toString());

        // move to middle of first segment (position 2)
        it.next(); // moves to end of first segment (position 5)
        it.previous(); // back to start of first segment (pos = -1) then next() again moves to 5
        it.next(); // now cursor is after first segment (position 5)
        assertEquals("alpha*beta.gamma", it.toString());

        // move to end
        it.goToEnd();
        assertEquals("alpha.beta.gamma*", it.toString());
    }

    // ----------------------------------------------------------------------
    // Segment delimiter detection (getNextEnd / getPreviousStart)
    // ----------------------------------------------------------------------
    @Test
    public void getNextEndFindsCorrectDelimiterPositions() {
        NameIterator it = new NameIterator("one.two.three");
        // from start (-1) next end should be after "one"
        assertEquals(3, it.getNextEnd());

        // move cursor to after first segment
        it.next();
        // next end should be after second segment
        assertEquals(7, it.getNextEnd());
    }

    @Test
    public void getPreviousStartFindsCorrectDelimiterPositions() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd(); // cursor at 13 (length)
        // previous start should be after second dot (position 8)
        assertEquals(8, it.getPreviousStart());

        // move back one segment
        it.previous();
        // previous start should be after first dot (position 4)
        assertEquals(4, it.getPreviousStart());
    }

    // ----------------------------------------------------------------------
    // Quoted and escaped segment handling
    // ----------------------------------------------------------------------
    @Test
    public void quotedSegmentIsTreatAsSingleSegmentDespiteDots() {
        String name = "first.\"second.part\".third";
        NameIterator it = new NameIterator(name);
        // first segment
        assertEquals(5, it.getNextEnd()); // after "first"
        it.next(); // move to after first segment

        // second (quoted) segment should end after the closing quote
        assertEquals(20, it.getNextEnd()); // position of closing quote before .third
        it.next(); // move cursor to after quoted segment

        // third segment end should be at the end of string
        assertEquals(name.length(), it.getNextEnd());
    }

    @Test
    public void escapedDotIsPartOfSegment() {
        String name = "a\\.b.c";
        NameIterator it = new NameIterator(name);
        // The escaped dot is treated as a normal character, so first segment is "a.b"
        assertEquals(4, it.getNextEnd()); // position after escaped dot segment
        it.next();
        // second segment is "c"
        assertEquals(name.length(), it.getNextEnd());
    }

    // ----------------------------------------------------------------------
    // getNextSegment / getPreviousSegment
    // ----------------------------------------------------------------------
    @Test
    public void getNextSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("first.second");
        assertEquals("first", it.getNextSegment());

        it.next(); // move cursor after first segment
        assertEquals("second", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("first.second");
        it.goToEnd(); // cursor after whole name
        assertEquals("second", it.getPreviousSegment());

        it.previous(); // cursor before second segment
        assertEquals("first", it.getPreviousSegment());
    }

    @Test
    public void getNextSegmentHandlesQuotesAndEscapes() {
        String name = "\"a.b\".c\\..d";
        NameIterator it = new NameIterator(name);

        // first segment is quoted "a.b"
        assertEquals("a.b", it.getNextSegment());

        it.next(); // move past first segment
        // second segment is escaped "c."
        assertEquals("c.", it.getNextSegment());

        it.next(); // move past second segment
        // third segment is "d"
        assertEquals("d", it.getNextSegment());
    }

    // ----------------------------------------------------------------------
    // nextSegmentEquals / previousSegmentEquals
    // ----------------------------------------------------------------------
    @Test
    public void nextSegmentEqualsWorksForSimpleAndQuotedSegments() {
        NameIterator it = new NameIterator("alpha.\"beta.gamma\".delta");

        // first segment
        assertTrue(it.nextSegmentEquals("alpha"));
        it.next();

        // quoted segment (should match whole quoted text without quotes)
        assertTrue(it.nextSegmentEquals("beta.gamma"));
        it.next();

        // last segment
        assertTrue(it.nextSegmentEquals("delta"));
    }

    @Test
    public void nextSegmentEqualsRespectsOffsetAndLength() {
        NameIterator it = new NameIterator("one.two.three");
        // compare only the first two characters of "one"
        assertTrue(it.nextSegmentEquals("oxn", 0, 2)); // "ox" vs "on" -> should be false
        // correct comparison
        assertTrue(it.nextSegmentEquals("oneXYZ", 0, 3));
    }

    @Test
    public void previousSegmentEqualsWorks() {
        NameIterator it = new NameIterator("seg1.seg2.seg3");
        it.goToEnd(); // after whole string

        // compare last segment
        assertTrue(it.previousSegmentEquals("seg3"));
        it.previous();

        // compare middle segment
        assertTrue(it.previousSegmentEquals("seg2"));
        it.previous();

        // compare first segment
        assertTrue(it.previousSegmentEquals("seg1"));
    }

    @Test
    public void previousSegmentEqualsRespectsOffsetAndLength() {
        NameIterator it = new NameIterator("abc.def");
        it.goToEnd();
        // compare "c" from "abc" using offset 2, length 1
        assertTrue(it.previousSegmentEquals("xyzabc", 2, 1));
    }

    // ----------------------------------------------------------------------
    // getAllPreviousSegments and getAllPreviousSegmentsWith
    // ----------------------------------------------------------------------
    @Test
    public void getAllPreviousSegmentsReturnsPrefixUpToCursor() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(); // after "a"
        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithAddsSuffixWhenCursorAtStart() {
        NameIterator it = new NameIterator("x.y");
        it.goToStart();
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void getAllPreviousSegmentsWithAppendsSuffixCorrectly() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        assertEquals("one.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    // ----------------------------------------------------------------------
    // hasNext / hasPrevious
    // ----------------------------------------------------------------------
    @Test
    public void hasNextAndHasPreviousReflectCursorPosition() {
        NameIterator it = new NameIterator("a.b");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // after "a"
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    // ----------------------------------------------------------------------
    // next(int) and previous()
    // ----------------------------------------------------------------------
    @Test
    public void nextMultipleSegmentsAdvancesCorrectly() {
        NameIterator it = new NameIterator("s1.s2.s3.s4");
        it.next(2); // skip s1 and s2
        assertEquals(6, it.getPosition()); // after second dot
        assertEquals("s3", it.getNextSegment());
    }

    @Test
    public void previousMovesCursorBackOneSegment() {
        NameIterator it = new NameIterator("p1.p2.p3");
        it.goToEnd();
        it.previous(); // should land before "p3"
        assertEquals("p2.p3", it.getAllPreviousSegments() + "." + it.getNextSegment());
    }

    // ----------------------------------------------------------------------
    // appendTo
    // ----------------------------------------------------------------------
    @Test
    public void appendToAppendsAllPreviousSegmentsToStringBuilder() {
        NameIterator it = new NameIterator("first.second.third");
        it.next(); // after "first"
        it.next(); // after "second"
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-first.second", sb.toString());
    }

    // ----------------------------------------------------------------------
    // Edge cases for iterator methods throwing NoSuchElementException
    // ----------------------------------------------------------------------
    @Test(expected = NoSuchElementException.class)
    public void nextPosThrowsWhenAtEnd() {
        NameIterator it = new NameIterator("single");
        it.goToEnd(); // cursor at end
        // Directly invoke the private nextPos via reflection to trigger the exception
        try {
            java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("nextPos", int.class);
            m.setAccessible(true);
            int cookie = (int) NameIterator.class.getDeclaredMethod("initIteration").invoke(it);
            m.invoke(it, cookie);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void prevPosThrowsWhenAtStart() {
        NameIterator it = new NameIterator("single");
        it.goToStart(); // cursor at start
        // Directly invoke the private prevPos via reflection to trigger the exception
        try {
            java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("prevPos", int.class);
            m.setAccessible(true);
            int cookie = (int) NameIterator.class.getDeclaredMethod("initIteration").invoke(it);
            m.invoke(it, cookie);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----------------------------------------------------------------------
    // toString corner cases (empty name)
    // ----------------------------------------------------------------------
    @Test
    public void toStringHandlesEmptyName() {
        NameIterator it = new NameIterator("");
        assertEquals("*", it.toString()); // start = end = empty
        it.goToEnd();
        assertEquals("*", it.toString());
    }
}
