package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NameIteratorTest {

    // -----------------------------------------------------------------
    // Constructor validation
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void constructorShouldRejectNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectTooLongName() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < sb.capacity(); i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectInvalidPositionNotOnDelimiter() {
        // Position 1 is not a '.' in "a.b"
        new NameIterator("a.b", 1);
    }

    @Test
    public void constructorAcceptsValidDelimiterPosition() {
        NameIterator it = new NameIterator("a.b", 1); // position on '.'
        assertEquals(1, it.getPosition());
    }

    // -----------------------------------------------------------------
    // Basic navigation helpers
    // -----------------------------------------------------------------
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

    @Test
    public void hasNextAndHasPreviousReflectCurrentCursor() {
        NameIterator it = new NameIterator("x");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to after the only segment
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    // -----------------------------------------------------------------
    // Segment navigation (next / previous)
    // -----------------------------------------------------------------
    @Test
    public void getNextEndFindsEndOfFirstSegment() {
        NameIterator it = new NameIterator("alpha.beta");
        assertEquals(5, it.getNextEnd()); // after "alpha"
    }

    @Test
    public void getPreviousStartFindsStartOfPreviousSegment() {
        NameIterator it = new NameIterator("alpha.beta", "alpha.beta".length());
        assertEquals(6, it.getPreviousStart()); // start of "beta"
    }

    @Test
    public void nextAdvancesCursorOverSegments() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        assertEquals(3, it.getPosition());

        it.next(); // after "two"
        assertEquals(7, it.getPosition());

        it.next(); // after "three"
        assertEquals(13, it.getPosition());
        assertFalse(it.hasNext());
    }

    @Test
    public void previousMovesCursorBackwardsOverSegments() {
        NameIterator it = new NameIterator("one.two.three", "one.two.three".length());
        it.previous(); // before "three"
        assertEquals(7, it.getPosition());

        it.previous(); // before "two"
        assertEquals(3, it.getPosition());

        it.previous(); // before "one"
        assertEquals(-1, it.getPosition());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void nextWithCountWorks() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(3);
        assertEquals(5, it.getPosition()); // after "c"
        it.next();
        assertEquals(7, it.getPosition()); // after "d"
    }

    // -----------------------------------------------------------------
    // Quoted and escaped segments
    // -----------------------------------------------------------------
    @Test
    public void quotedSegmentIsHandledAsSingleUnit() {
        NameIterator it = new NameIterator("\"a.b\".c");
        // The whole quoted part should be one segment
        assertEquals(5, it.getNextEnd()); // position of closing quote
        assertEquals("\"a.b\"", it.getNextSegment());
    }

    @Test
    public void escapedDotIsNotTreatedAsDelimiter() {
        NameIterator it = new NameIterator("first\\.second.third");
        // first\.second is a single segment because the dot is escaped
        assertEquals(13, it.getNextEnd()); // after escaped segment
        assertEquals("first\\.second", it.getNextSegment());
        it.next(); // move to next segment ("third")
        assertEquals("third", it.getNextSegment());
    }

    @Test
    public void backslashEscapesQuoteInsideQuotedSegment() {
        NameIterator it = new NameIterator("\"a\\\"b\".c");
        // Inside quotes, \" should be treated as a literal quote
        assertEquals(6, it.getNextEnd()); // position of closing quote
        assertEquals("\"a\\\"b\"", it.getNextSegment());
    }

    // -----------------------------------------------------------------
    // Segment equality checks
    // -----------------------------------------------------------------
    @Test
    public void nextSegmentEqualsMatchesExactSegment() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo"));
        it.next(); // skip "foo."
        assertTrue(it.nextSegmentEquals("bar"));
    }

    @Test
    public void nextSegmentEqualsDetectsMismatch() {
        NameIterator it = new NameIterator("abc.def");
        assertFalse(it.nextSegmentEquals("ab"));
        assertFalse(it.nextSegmentEquals("xyz"));
    }

    @Test
    public void nextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // compare only the "bet" part of "beta"
        assertFalse(it.nextSegmentEquals("bet", 0, 3));
        // compare the whole "beta"
        assertTrue(it.nextSegmentEquals("beta", 0, 4));
    }

    @Test
    public void previousSegmentEqualsWorks() {
        NameIterator it = new NameIterator("one.two.three", "one.two.three".length());
        assertTrue(it.previousSegmentEquals("three"));
        it.previous(); // move before "three"
        assertTrue(it.previousSegmentEquals("two"));
        it.previous(); // move before "two"
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void previousSegmentEqualsDetectsMismatch() {
        NameIterator it = new NameIterator("a.b.c", "a.b.c".length());
        assertFalse(it.previousSegmentEquals("x"));
    }

    @Test
    public void previousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("prefix.suffix", "prefix.suffix".length());
        // compare only "suf" part of "suffix"
        assertFalse(it.previousSegmentEquals("suf", 0, 3));
        // compare full "suffix"
        assertTrue(it.previousSegmentEquals("suffix", 0, 6));
    }

    // -----------------------------------------------------------------
    // Segment extraction helpers
    // -----------------------------------------------------------------
    @Test
    public void getNextSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("first.second");
        assertEquals("first", it.getNextSegment());
        it.next(); // move past first
        assertEquals("second", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("first.second", "first.second".length());
        assertEquals("second", it.getPreviousSegment());
        it.previous(); // move before second
        assertEquals("first", it.getPreviousSegment());
    }

    @Test
    public void getAllPreviousSegmentsWorksAtStartAndMiddle() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("", it.getAllPreviousSegments()); // at start
        it.next(); // after "a"
        assertEquals("a", it.getAllPreviousSegments());
        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithSuffixAppendsCorrectly() {
        NameIterator it = new NameIterator("x.y", "x.y".length());
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
        it.previous(); // before "y"
        assertEquals("x.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    // -----------------------------------------------------------------
    // toString visual representation
    // -----------------------------------------------------------------
    @Test
    public void toStringShowsCursorAtStart() {
        NameIterator it = new NameIterator("hello.world");
        assertEquals("*hello.world", it.toString());
    }

    @Test
    public void toStringShowsCursorAtEnd() {
        NameIterator it = new NameIterator("hello.world", "hello.world".length());
        assertEquals("hello.world*", it.toString());
    }

    @Test
    public void toStringShowsCursorInMiddleReplacesCharacter() {
        NameIterator it = new NameIterator("abc.def");
        // cursor after "abc" (position 3)
        it.next();
        assertEquals("abc*def", it.toString());
    }

    // -----------------------------------------------------------------
    // appendTo and getName
    // -----------------------------------------------------------------
    @Test
    public void appendToCopiesAllPreviousSegmentsIntoBuilder() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        it.next(); // after "two"
        StringBuilder sb = new StringBuilder();
        it.appendTo(sb);
        assertEquals("one.two", sb.toString());
    }

    @Test
    public void getNameReturnsOriginalName() {
        String name = "some.name";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }

    // -----------------------------------------------------------------
    // Edge cases: empty name and single character name
    // -----------------------------------------------------------------
    @Test
    public void emptyNameHasNoSegmentsAndBehavesCorrectly() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getPosition());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getNextSegment());
        assertEquals("*", it.toString());
    }

    @Test
    public void singleCharacterNameWorks() {
        NameIterator it = new NameIterator("x");
        assertTrue(it.hasNext());
        assertEquals("x", it.getNextSegment());
        it.next();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("x", it.getPreviousSegment());
    }

    // -----------------------------------------------------------------
    // Exception paths for iteration beyond bounds
    // -----------------------------------------------------------------
    @Test(expected = java.util.NoSuchElementException.class)
    public void nextPosThrowsWhenAtEnd() {
        NameIterator it = new NameIterator("a");
        // Move to end
        it.next();
        // Directly invoke the private nextPos via reflection to trigger the exception
        try {
            java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("nextPos", int.class);
            m.setAccessible(true);
            int cookie = (int) m.invoke(it, it.initIteration()); // will be at end
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void prevPosThrowsWhenAtStart() {
        NameIterator it = new NameIterator("a");
        // Directly invoke the private prevPos via reflection
        try {
            java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("prevPos", int.class);
            m.setAccessible(true);
            m.invoke(it, it.initIteration()); // start position -1
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
