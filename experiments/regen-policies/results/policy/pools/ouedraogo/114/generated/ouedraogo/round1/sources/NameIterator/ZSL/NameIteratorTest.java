package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 tests for {@link NameIterator}.
 */
public class NameIteratorTest {

    /* -------------------------------------------------------------
     *  Constructor validation
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooLongName() {
        // Build a string longer than NameIterator.MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsInvalidPosNegativeLessThanMinusOne() {
        new NameIterator("a.b", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsPosBeyondLength() {
        new NameIterator("a.b", 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsPosNotOnDelimiter() {
        // Position 1 is on the character 'b', not a '.' delimiter
        new NameIterator("ab.c", 1);
    }

    @Test
    public void constructorAcceptsValidDelimiterPositions() {
        // Position at '.' (index 2) is allowed
        NameIterator it = new NameIterator("ab.c", 2);
        assertEquals(2, it.getPosition());
    }

    @Test
    public void constructorStartAtEndFlagWorks() {
        NameIterator it = new NameIterator("foo.bar", true);
        assertEquals("foo.bar".length(), it.getPosition());
    }

    /* -------------------------------------------------------------
     *  Basic navigation (goToStart / goToEnd / hasNext / hasPrevious)
     * ------------------------------------------------------------- */

    @Test
    public void goToStartAndEndChangePositionCorrectly() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertEquals("one.two.three".length(), it.getPosition());
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void hasNextAndHasPreviousReflectCursor() {
        NameIterator it = new NameIterator("a.b");
        assertFalse(it.hasPrevious()); // cursor at start (-1)
        assertTrue(it.hasNext());

        it.next(); // move to first delimiter (position 1)
        assertTrue(it.hasPrevious());
        assertTrue(it.hasNext());

        it.goToEnd();
        assertTrue(it.hasPrevious());
        assertFalse(it.hasNext());
    }

    /* -------------------------------------------------------------
     *  next() / previous() – movement and boundary exceptions
     * ------------------------------------------------------------- */

    @Test
    public void nextMovesToEndOfCurrentSegment() {
        NameIterator it = new NameIterator("first.second.third");
        it.next(); // should stop on first '.'
        assertEquals(5, it.getPosition()); // "first".length == 5
        assertEquals("first", it.getAllPreviousSegments());

        it.next(); // move to second '.'
        assertEquals(12, it.getPosition()); // "first.second".length == 12
    }

    @Test(expected = NoSuchElementException.class)
    public void nextThrowsWhenAlreadyAtEnd() {
        NameIterator it = new NameIterator("x");
        it.goToEnd(); // cursor at length == 1
        it.next();    // should throw
    }

    @Test
    public void previousMovesToStartOfPreviousSegment() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd(); // position = 5
        it.previous(); // should land on start of "c": index 4 (character 'c')
        assertEquals(4, it.getPosition());
        assertEquals("a.b", it.getAllPreviousSegments());

        it.previous(); // now on start of "b"
        assertEquals(2, it.getPosition());
    }

    @Test(expected = NoSuchElementException.class)
    public void previousThrowsWhenAlreadyAtStart() {
        NameIterator it = new NameIterator("abc");
        it.goToStart(); // position = -1
        it.previous();   // should throw
    }

    /* -------------------------------------------------------------
     *  Segment delimiter detection – quoted and escaped characters
     * ------------------------------------------------------------- */

    @Test
    public void quotedSegmentTreatsDotAsLiteral() {
        String name = "\"foo.bar\".baz";
        NameIterator it = new NameIterator(name);
        // First segment should be the quoted "foo.bar"
        String first = it.getNextSegment();
        assertEquals("foo.bar", first);

        // After consuming the first segment, cursor should be on the '.' after the closing quote
        assertEquals(9, it.getPosition()); // position of delimiter after quoted part

        // Second segment is "baz"
        it.next();
        assertEquals("baz", it.getNextSegment());
    }

    @Test
    public void escapedDotIsNotASeparator() {
        String name = "a\\.b.c";
        NameIterator it = new NameIterator(name);
        // The first segment should be "a.b" (the escaped dot is part of the segment)
        assertEquals("a.b", it.getNextSegment());

        // Move to the next segment and verify it's "c"
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void escapedBackslashHandledCorrectlyInPrevIteration() {
        String name = "path\\\\.to.file"; // literal backslash escaped twice, then a dot
        NameIterator it = new NameIterator(name);
        it.goToEnd(); // position after last character
        // previous segment should be "file"
        assertEquals("file", it.getPreviousSegment());

        // previous again should give "to"
        it.previous();
        assertEquals("to", it.getPreviousSegment());

        // previous again should give "path\\"
        it.previous();
        assertEquals("path\\", it.getPreviousSegment());
    }

    /* -------------------------------------------------------------
     *  nextSegmentEquals / previousSegmentEquals
     * ------------------------------------------------------------- */

    @Test
    public void nextSegmentEqualsWorksWithPlainSegments() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue(it.nextSegmentEquals("alpha"));
        assertFalse(it.nextSegmentEquals("alph"));
        assertTrue(it.nextSegmentEquals("beta"));
        assertTrue(it.nextSegmentEquals("gamma"));
    }

    @Test
    public void nextSegmentEqualsHandlesQuotedSegments() {
        NameIterator it = new NameIterator("\"a.b.c\".d");
        assertTrue(it.nextSegmentEquals("a.b.c"));
        assertTrue(it.nextSegmentEquals("d"));
    }

    @Test
    public void previousSegmentEqualsWorks() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd(); // cursor after "three"
        assertTrue(it.previousSegmentEquals("three"));
        it.previous(); // move to start of "three"
        assertTrue(it.previousSegmentEquals("two"));
        it.previous();
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void previousSegmentEqualsHandlesEscapedDot() {
        NameIterator it = new NameIterator("a\\.b.c");
        it.goToEnd(); // after "c"
        assertTrue(it.previousSegmentEquals("c"));
        it.previous(); // now on "a.b"
        assertTrue(it.previousSegmentEquals("a.b"));
    }

    /* -------------------------------------------------------------
     *  getPreviousStart / getNextEnd – internal cursor calculations
     * ------------------------------------------------------------- */

    @Test
    public void getPreviousStartReturnsStartIndexOfPreviousSegment() {
        NameIterator it = new NameIterator("first.second.third");
        it.goToEnd(); // after "third"
        // previous start should be the index of 't' in "third" (12)
        assertEquals(12, it.getPreviousStart());
        // after moving previous, cursor becomes 11 (character before delimiter)
        it.previous();
        assertEquals(11, it.getPosition());
    }

    @Test
    public void getNextEndReturnsDelimiterPositionOrEnd() {
        NameIterator it = new NameIterator("a.b.c");
        // from start (-1) next end should be index of first '.'
        assertEquals(1, it.getNextEnd());
        it.next(); // move to first delimiter
        // now next end should be second '.' at index 3
        assertEquals(3, it.getNextEnd());
        it.next(); // move to second delimiter
        // final segment ends at string length (5)
        assertEquals(5, it.getNextEnd());
    }

    /* -------------------------------------------------------------
     *  getAllPreviousSegments / getAllPreviousSegmentsWith
     * ------------------------------------------------------------- */

    @Test
    public void getAllPreviousSegmentsWorksAtVariousPositions() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("", it.getAllPreviousSegments()); // start

        it.next(); // after first '.'
        assertEquals("a", it.getAllPreviousSegments());

        it.next(); // after second '.'
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithAppendsSuffixCorrectly() {
        NameIterator it = new NameIterator("x.y");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix")); // at start

        it.next(); // after first '.'
        assertEquals("x.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    /* -------------------------------------------------------------
     *  toString representation
     * ------------------------------------------------------------- */

    @Test
    public void toStringShowsCursorWithAsterisk() {
        NameIterator it = new NameIterator("alpha.beta");
        assertEquals("*alpha.beta", it.toString()); // at start

        it.next(); // move to first delimiter (position 5)
        assertEquals("alpha*beta", it.toString());

        it.goToEnd();
        assertEquals("alpha.beta*", it.toString());
    }

    /* -------------------------------------------------------------
     *  appendTo – should append all previous segments to a StringBuilder
     * ------------------------------------------------------------- */

    @Test
    public void appendToCopiesPreviousSegments() {
        NameIterator it = new NameIterator("segment1.segment2.segment3");
        it.next(); // after first '.'
        StringBuilder sb = new StringBuilder("prefix:");
        it.appendTo(sb);
        assertEquals("prefix:segment1", sb.toString());

        it.next(); // after second '.'
        sb.setLength(0);
        sb.append("X");
        it.appendTo(sb);
        assertEquals("Xsegment1.segment2", sb.toString());
    }

    /* -------------------------------------------------------------
     *  Edge cases – empty name and single‑character name
     * ------------------------------------------------------------- */

    @Test
    public void emptyNameHasNoSegments() {
        NameIterator it = new NameIterator("");
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getNextSegment());
        assertEquals("", it.getPreviousSegment());
        assertEquals("*", it.toString());
    }

    @Test
    public void singleCharacterNameBehavesCorrectly() {
        NameIterator it = new NameIterator("Z");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // next() should move cursor to end (position 1)
        it.next();
        assertEquals(1, it.getPosition());
        assertEquals("Z", it.getAllPreviousSegments());

        // now hasNext is false, hasPrevious true
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // previous() should bring us back before the character
        it.previous();
        assertEquals(-1, it.getPosition());
    }
}
