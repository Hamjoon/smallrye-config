package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NameIteratorTest {

    /* ----------------------------------------------------------------------
     * Constructor validation
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooLongName() {
        // MAX_LENGTH is 2048 – build a string that is one char longer
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsInvalidPositionNotAtDelimiter() {
        // Position 1 is not a '.' in the name "ab.c"
        new NameIterator("ab.c", 1);
    }

    @Test
    public void constructorAcceptsValidPositionAtDelimiter() {
        NameIterator it = new NameIterator("ab.c", 2); // '.' at index 2
        assertEquals(2, it.getPosition());
    }

    @Test
    public void constructorStartAtEndFlagWorks() {
        NameIterator it = new NameIterator("foo.bar", true);
        assertEquals("foo.bar".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* ----------------------------------------------------------------------
     * Basic navigation helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void goToEndAndStartWork() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd();
        assertEquals(5, it.getPosition());
        assertFalse(it.hasNext());
        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void hasNextAndHasPreviousReflectPosition() {
        NameIterator it = new NameIterator("x");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // moves to end
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* ----------------------------------------------------------------------
     * toString representation
     * ---------------------------------------------------------------------- */

    @Test
    public void toStringShowsCursorCorrectly() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertEquals("*alpha.beta.gamma", it.toString());

        it.next(); // moves to first segment end (position of '.')
        assertEquals("alpha*beta.gamma", it.toString());

        it.goToEnd();
        assertEquals("alpha.beta.gamma*", it.toString());
    }

    /* ----------------------------------------------------------------------
     * Segment boundary calculations
     * ---------------------------------------------------------------------- */

    @Test
    public void getPreviousStartAndNextEndSimple() {
        NameIterator it = new NameIterator("one.two.three");
        // initially cursor at -1; next end should be position of first '.'
        assertEquals(3, it.getNextEnd()); // after "one"
        // move cursor to after first segment
        it.next();
        // previous start should be 0 (beginning of "one")
        assertEquals(0, it.getPreviousStart());
    }

    @Test
    public void getPreviousStartAndNextEndWithQuotesAndEscapes() {
        // Name:  a."b.c".d   – the middle segment contains a dot inside quotes
        NameIterator it = new NameIterator("a.\"b.c\".d");
        // Move to after first segment (position of first '.')
        it.next(); // pos = 1 (the dot after 'a')
        // Next end should skip quoted segment and land on dot after closing quote
        assertEquals(8, it.getNextEnd()); // index of '.' after "\"b.c\""
        // Move to that position
        it.next(); // now cursor at 8
        // Previous start should be start of quoted segment (index 2)
        assertEquals(2, it.getPreviousStart());
    }

    /* ----------------------------------------------------------------------
     * nextSegmentEquals / previousSegmentEquals
     * ---------------------------------------------------------------------- */

    @Test
    public void nextSegmentEqualsMatchesSimpleSegment() {
        NameIterator it = new NameIterator("foo.bar.baz");
        assertTrue(it.nextSegmentEquals("foo"));
        it.next(); // move cursor after "foo"
        assertTrue(it.nextSegmentEquals("bar"));
        it.next(); // after "bar"
        assertTrue(it.nextSegmentEquals("baz"));
        // No more segments
        assertFalse(it.hasNext());
    }

    @Test
    public void nextSegmentEqualsHandlesQuotedAndEscapedCharacters() {
        // Segment:  "a.b\"c\\d".  The quotes make the dot part of the segment,
        // and there is an escaped quote and backslash inside.
        NameIterator it = new NameIterator("\"a.b\\\"c\\\\d\".next");
        assertTrue(it.nextSegmentEquals("a.b\"c\\d"));
        it.next(); // move past the quoted segment
        assertTrue(it.nextSegmentEquals("next"));
    }

    @Test
    public void previousSegmentEqualsMatchesSimpleSegment() {
        NameIterator it = new NameIterator("first.second.third");
        // Move cursor to end
        it.goToEnd();
        // previous segment should be "third"
        assertTrue(it.previousSegmentEquals("third"));
        it.previous(); // move before "third"
        assertTrue(it.previousSegmentEquals("second"));
        it.previous(); // move before "second"
        assertTrue(it.previousSegmentEquals("first"));
    }

    @Test
    public void previousSegmentEqualsHandlesQuotesAndEscapes() {
        NameIterator it = new NameIterator("pre.\"q.r\\\"s\".post");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("post"));
        it.previous(); // now cursor before "post"
        assertTrue(it.previousSegmentEquals("q.r\"s"));
        it.previous(); // before quoted segment
        assertTrue(it.previousSegmentEquals("pre"));
    }

    /* ----------------------------------------------------------------------
     * getNextSegment / getPreviousSegment
     * ---------------------------------------------------------------------- */

    @Test
    public void getNextSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("a", it.getNextSegment());
        it.next(); // after first '.'
        assertEquals("b", it.getNextSegment());
    }

    @Test
    public void getNextSegmentHandlesQuotedAndEscaped() {
        NameIterator it = new NameIterator("\"x.y\\\"z\".end");
        assertEquals("x.y\"z", it.getNextSegment());
        it.next();
        assertEquals("end", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertEquals("three", it.getPreviousSegment());
        it.previous();
        assertEquals("two", it.getPreviousSegment());
    }

    @Test
    public void getPreviousSegmentHandlesQuotesAndEscapes() {
        NameIterator it = new NameIterator("start.\"a.b\\\"c\".finish");
        it.goToEnd();
        assertEquals("finish", it.getPreviousSegment());
        it.previous();
        assertEquals("a.b\"c", it.getPreviousSegment());
    }

    /* ----------------------------------------------------------------------
     * getAllPreviousSegments and with suffix
     * ---------------------------------------------------------------------- */

    @Test
    public void getAllPreviousSegmentsWorksAtVariousPositions() {
        NameIterator it = new NameIterator("seg1.seg2.seg3");
        assertEquals("", it.getAllPreviousSegments()); // at start

        it.next(); // after first segment
        assertEquals("seg1", it.getAllPreviousSegments());

        it.next(); // after second segment
        assertEquals("seg1.seg2", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithSuffixAppendsCorrectly() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix")); // at start

        it.next(); // after 'a'
        assertEquals("a.suffix", it.getAllPreviousSegmentsWith("suffix"));

        it.next(); // after 'b'
        assertEquals("a.b.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    /* ----------------------------------------------------------------------
     * appendTo
     * ---------------------------------------------------------------------- */

    @Test
    public void appendToCopiesAllPreviousSegmentsIntoBuilder() {
        NameIterator it = new NameIterator("x.y.z");
        it.next(); // after 'x'
        it.next(); // after 'y'
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-x.y", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * next() and previous() state changes
     * ---------------------------------------------------------------------- */

    @Test
    public void nextAndPreviousAdvanceCursorCorrectly() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.next(); // after first segment
        assertEquals(5, it.getPosition()); // index of first '.'

        it.next(); // after second segment
        assertEquals(10, it.getPosition()); // index of second '.'

        it.previous(); // move back to start of second segment
        assertEquals(5, it.getPosition());

        it.previous(); // back to start of first segment
        assertEquals(-1, it.getPosition());
    }

    /* ----------------------------------------------------------------------
     * Edge cases with empty name and single-character name
     * ---------------------------------------------------------------------- */

    @Test
    public void emptyNameHasNoSegments() {
        NameIterator it = new NameIterator("");
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getAllPreviousSegmentsWith("suffix"));
        assertEquals("", it.toString());
    }

    @Test
    public void singleCharacterNameBehavesCorrectly() {
        NameIterator it = new NameIterator("z");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        assertEquals("z", it.getNextSegment());
        it.next();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // previous segment should be the whole name
        assertEquals("z", it.getPreviousSegment());
    }

    /* ----------------------------------------------------------------------
     * Internal state validation through public API
     * ---------------------------------------------------------------------- */

    @Test
    public void getNameReturnsOriginalStringUnchanged() {
        String name = "complex.name\"with\".quotes";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }

    @Test
    public void toStringShowsAsteriskAtCorrectPositionWhenInsideQuotedSegment() {
        NameIterator it = new NameIterator("pre.\"a.b\".post");
        // Move cursor to inside the quoted segment (position of 'b')
        it.next(); // after first segment (pos=3)
        it.next(); // after quoted segment (pos=9) – cursor after closing quote
        it.previous(); // back to start of quoted segment (pos=2)
        // Now cursor is at the opening quote, which is not a delimiter, but we can still test toString
        assertThat(it.toString(), containsString("*\"a.b\""));
    }
}
