package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class NameIteratorTest {

    /* ----------------------------------------------------------------------
     *  Basic behaviour tests – one per public method
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_simpleName_initialisesPositionMinusOne() {
        NameIterator it = new NameIterator("a.b");
        assertEquals(-1, it.getPosition());
        assertEquals("a.b", it.getName());
    }

    @Test
    public void constructor_startAtEnd_setsPositionToLength() {
        NameIterator it = new NameIterator("a.b", true);
        assertEquals("a.b".length(), it.getPosition());
    }

    @Test
    public void constructor_withExplicitPos_validatesPos() {
        NameIterator it = new NameIterator("a.b", 1); // position at the dot
        assertEquals(1, it.getPosition());
    }

    @Test
    public void goToEnd_movesCursorToStringEnd() {
        NameIterator it = new NameIterator("x.y");
        it.goToEnd();
        assertEquals("x.y".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void goToStart_movesCursorBeforeFirstChar() {
        NameIterator it = new NameIterator("x.y");
        it.goToEnd();
        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void getPosition_returnsCurrentPos() {
        NameIterator it = new NameIterator("abc");
        assertEquals(-1, it.getPosition());
        it.next(); // moves to end of first segment ("abc")
        assertEquals(3, it.getPosition());
    }

    @Test
    public void getPreviousStart_returnsStartIndexOfPreviousSegment() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd(); // cursor after "three"
        int start = it.getPreviousStart(); // start of "three"
        assertEquals(9, start); // "one.two." length = 8, plus 1 = 9
    }

    @Test
    public void getNextEnd_returnsEndIndexOfNextSegment() {
        NameIterator it = new NameIterator("one.two.three");
        int end = it.getNextEnd(); // end of first segment "one"
        assertEquals(3, end);
    }

    @Test
    public void nextSegmentEquals_exactMatch_returnsTrue() {
        NameIterator it = new NameIterator("alpha.beta");
        assertTrue(it.nextSegmentEquals("alpha"));
    }

    @Test
    public void nextSegmentEquals_partialMatch_returnsFalse() {
        NameIterator it = new NameIterator("alpha.beta");
        assertFalse(it.nextSegmentEquals("alph"));
    }

    @Test
    public void nextSegmentEquals_withOffsets_returnsTrue() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foobar", 3, 3)); // compare "bar"
    }

    @Test
    public void getNextSegment_returnsFirstSegment() {
        NameIterator it = new NameIterator("first.second");
        assertEquals("first", it.getNextSegment());
    }

    @Test
    public void getNextSegment_usingBuilder_appendsCorrectly() {
        NameIterator it = new NameIterator("first.second");
        StringBuilder sb = new StringBuilder("prefix-");
        it.getNextSegment(sb);
        assertEquals("prefix-first", sb.toString());
    }

    @Test
    public void previousSegmentEquals_exactMatch_returnsTrue() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd(); // after "c"
        assertTrue(it.previousSegmentEquals("c"));
    }

    @Test
    public void previousSegmentEquals_mismatch_returnsFalse() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd();
        assertFalse(it.previousSegmentEquals("x"));
    }

    @Test
    public void previousSegmentEquals_withOffsets_returnsTrue() {
        NameIterator it = new NameIterator("xyz.abc");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("123abc", 3, 3));
    }

    @Test
    public void getPreviousSegment_returnsLastSegment() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertEquals("three", it.getPreviousSegment());
    }

    @Test
    public void getAllPreviousSegments_atStart_returnsEmptyString() {
        NameIterator it = new NameIterator("a.b");
        assertEquals("", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegments_midString_returnsPrefix() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        assertEquals("one", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWith_atStart_returnsSuffixOnly() {
        NameIterator it = new NameIterator("x.y");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void getAllPreviousSegmentsWith_midString_returnsPrefixPlusSuffix() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one"
        assertEquals("one.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void hasNext_and_hasPrevious_behaveAccordingly() {
        NameIterator it = new NameIterator("a.b");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to after first segment
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void next_movesCursorToEndOfCurrentSegment() {
        NameIterator it = new NameIterator("seg1.seg2");
        it.next();
        assertEquals(5, it.getPosition()); // "seg1." length = 5
    }

    @Test
    public void next_multipleSegments_movesCursorForward() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(2);
        assertEquals(4, it.getPosition()); // after "b."
    }

    @Test
    public void previous_movesCursorToStartOfPreviousSegment() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd(); // after "c"
        it.previous();
        // After previous() the internal position is start‑1, therefore
        // getPosition() now points to the delimiter before "c"
        assertEquals(2, it.getPosition());
    }

    @Test
    public void getName_returnsOriginalString() {
        NameIterator it = new NameIterator("my.name");
        assertEquals("my.name", it.getName());
    }

    @Test
    public void toString_formatsCursorCorrectly() {
        NameIterator it = new NameIterator("abc.def");
        assertEquals("*abc.def", it.toString()); // at start

        it.next(); // after "abc"
        assertEquals("abc*def", it.toString());

        it.goToEnd();
        assertEquals("abc.def*", it.toString());
    }

    @Test
    public void appendTo_appendsAllPreviousSegments() {
        NameIterator it = new NameIterator("part1.part2");
        it.next(); // after first segment
        StringBuilder sb = new StringBuilder(">>");
        it.appendTo(sb);
        assertEquals(">>part1", sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_nullName_throwsNPE() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nameTooLong_throwsIAE() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_posBelowMinusOne_throwsIAE() {
        new NameIterator("abc", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_posAboveLength_throwsIAE() {
        new NameIterator("abc", 4);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_posNotOnDelimiter_throwsIAE() {
        new NameIterator("a.b", 0); // 0 is not a delimiter
    }

    @Test
    public void quotedSegment_isTreatedAsSingleSegment() {
        NameIterator it = new NameIterator("\"a.b\".c");
        assertEquals("a.b", it.getNextSegment());
        it.next(); // skip delimiter
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void escapedDot_isPartOfSegment() {
        NameIterator it = new NameIterator("a\\.b.c");
        assertEquals("a.b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void backslashEscapesQuoteInsideQuotedSegment() {
        NameIterator it = new NameIterator("\"a\\\"b\".c");
        assertEquals("a\"b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test(expected = NoSuchElementException.class)
    public void nextPos_atEnd_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("single");
        it.goToEnd();
        // getNextEnd internally calls nextPos which will throw
        it.getNextEnd();
    }

    @Test(expected = NoSuchElementException.class)
    public void prevPos_atStart_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("single");
        // getPreviousStart will invoke prevPos which throws when at start
        it.getPreviousStart();
    }

    @Test
    public void consecutiveDots_produceEmptySegment() {
        NameIterator it = new NameIterator("a..b");
        assertEquals("a", it.getNextSegment());
        it.next(); // move past first delimiter
        assertEquals("", it.getNextSegment()); // empty segment between ".."
        it.next(); // move past second delimiter
        assertEquals("b", it.getNextSegment());
    }

    @Test
    public void nextSegmentEquals_offsetAndLengthBeyondString_returnsFalse() {
        NameIterator it = new NameIterator("alpha.beta");
        assertFalse(it.nextSegmentEquals("alpha", 0, 10));
    }
}
