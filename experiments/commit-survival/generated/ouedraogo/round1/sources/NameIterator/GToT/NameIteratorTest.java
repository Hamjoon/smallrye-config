package io.smallrye.config;

// Required imports
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NameIterator}.
 *
 * The tests are organised in three logical groups:
 * <ul>
 *   <li>Construction & basic cursor navigation (goToStart / goToEnd / getPosition / hasNext / hasPrevious)</li>
 *   <li>Segment extraction and comparison (next/previous segment methods, quoted/escaped handling)</li>
 *   <li>Edge‑case & exception handling (invalid arguments, length limits, end‑of‑string navigation, toString formatting)</li>
 * </ul>
 *
 * All public methods of {@code NameIterator} are exercised at least once,
 * and critical edge cases are covered with dedicated tests.
 */
public class NameIteratorTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  PUBLIC METHOD LIST (extracted from the source)                     */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   NameIterator(String name)
    //   NameIterator(String name, boolean startAtEnd)
    //   NameIterator(String name, int pos)

    // Navigation / cursor helpers
    //   void goToEnd()
    //   void goToStart()
    //   int getPosition()
    //   boolean hasNext()
    //   boolean hasPrevious()
    //   void next()
    //   void next(int segments)
    //   void previous()
    //   String getName()
    //   String toString()
    //   void appendTo(StringBuilder sb)

    // Segment utilities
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

    /* ---------------------------------------------------------------------- */
    /* 2.  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_simpleString_initialPositionMinusOne() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void constructor_startAtEnd_placesCursorAtEnd() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertEquals("a.b.c".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void constructor_withExplicitPos_validDelimiter() {
        // position points to the '.' between b and c
        NameIterator it = new NameIterator("a.b.c", 3);
        assertEquals(3, it.getPosition());
    }

    @Test
    public void goToStart_and_goToEnd_workCorrectly() {
        NameIterator it = new NameIterator("x.y");
        it.goToEnd();
        assertEquals(3, it.getPosition()); // length of "x.y"
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void hasNext_and_hasPrevious_reflectCursor() {
        NameIterator it = new NameIterator("segment");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to end of first (and only) segment
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void next_and_previous_moveAcrossSegments() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // moves to end of "one"
        assertEquals(3, it.getPosition()); // position of the '.' after "one"
        it.next(); // moves to end of "two"
        assertEquals(7, it.getPosition()); // position of the '.' after "two"
        it.previous(); // back to start of "two"
        assertEquals(4, it.getPosition()); // start index of "two"
        it.previous(); // back to start of "one"
        assertEquals(0, it.getPosition());
    }

    @Test
    public void next_intSegments_advancesMultipleSegments() {
        NameIterator it = new NameIterator("a.b.c.d");
        it.next(3);
        assertEquals(7, it.getPosition()); // after third '.' => start of "d"
    }

    @Test
    public void getName_returnsOriginalString() {
        String name = "my.config.key";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }

    @Test
    public void toString_showsCursorWithAsterisk() {
        NameIterator it = new NameIterator("alpha.beta");
        // cursor at start (-1)
        assertEquals("*alpha.beta", it.toString());

        it.next(); // after "alpha"
        assertEquals("alpha*beta", it.toString());

        it.goToEnd();
        assertEquals("alpha.beta*", it.toString());
    }

    @Test
    public void appendTo_appendsAllPreviousSegments() {
        NameIterator it = new NameIterator("first.second.third");
        it.next(); // after "first"
        StringBuilder sb = new StringBuilder("prefix:");
        it.appendTo(sb);
        assertEquals("prefix:first", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  SEGMENT EXTRACTION & COMPARISON                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getNextSegment_simple() {
        NameIterator it = new NameIterator("part1.part2");
        assertEquals("part1", it.getNextSegment());
        it.next(); // move cursor to after first segment
        assertEquals("part2", it.getNextSegment());
    }

    @Test
    public void getPreviousSegment_simple() {
        NameIterator it = new NameIterator("segmentA.segmentB");
        it.goToEnd(); // cursor after whole string
        assertEquals("segmentB", it.getPreviousSegment());
        it.previous(); // move before segmentB
        assertEquals("segmentA", it.getPreviousSegment());
    }

    @Test
    public void nextSegmentEquals_matchesExactly() {
        NameIterator it = new NameIterator("foo.bar.baz");
        assertTrue(it.nextSegmentEquals("foo"));
        it.next(); // skip delimiter
        assertTrue(it.nextSegmentEquals("bar"));
        it.next();
        assertTrue(it.nextSegmentEquals("baz"));
    }

    @Test
    public void nextSegmentEquals_withOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue(it.nextSegmentEquals("alphabetagamma", 0, 5)); // "alpha"
        it.next();
        assertTrue(it.nextSegmentEquals("alphabetagamma", 5, 4)); // "beta"
    }

    @Test
    public void previousSegmentEquals_matchesExactly() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("three"));
        it.previous();
        assertTrue(it.previousSegmentEquals("two"));
        it.previous();
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void previousSegmentEquals_withOffsetAndLength() {
        NameIterator it = new NameIterator("abc.def.ghi");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("defghi", 0, 3)); // matches "ghi"
        it.previous();
        assertTrue(it.previousSegmentEquals("defghi", 3, 3)); // matches "def"
    }

    @Test
    public void getAllPreviousSegments_and_WithSuffix() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // after "a"
        assertEquals("a", it.getAllPreviousSegments());
        assertEquals("a.suffix", it.getAllPreviousSegmentsWith("suffix"));

        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
        assertEquals("a.b.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void quotedSegment_treatedAsSingleUnit() {
        // The dot inside quotes must NOT be a delimiter
        NameIterator it = new NameIterator("\"a.b\".c");
        assertEquals("\"a.b\"", it.getNextSegment());
        it.next(); // move to after the quoted segment delimiter
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void escapedDot_isPartOfSegment() {
        // Backslash escapes the dot, making it part of the segment
        NameIterator it = new NameIterator("a\\.b.c");
        assertEquals("a.b", it.getNextSegment()); // escaped dot is literal
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    @Test
    public void escapedQuote_insideQuotedSegment() {
        // \" inside a quoted segment should be treated as a literal quote
        NameIterator it = new NameIterator("\"a\\\"b\".c");
        assertEquals("a\"b", it.getNextSegment());
        it.next();
        assertEquals("c", it.getNextSegment());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  EDGE CASES & EXCEPTION TESTS                                      */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nameTooLong_throws() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('x');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidPos_notAtDelimiter_throws() {
        // Position 1 is not a delimiter in "ab.c"
        new NameIterator("ab.c", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativePosOtherThanMinusOne_throws() {
        // -2 is out of allowed range
        new NameIterator("test", -2);
    }

    @Test(expected = NoSuchElementException.class)
    public void next_whenAtEnd_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("single");
        it.goToEnd(); // cursor after the whole name
        it.next();   // should fail
    }

    @Test(expected = NoSuchElementException.class)
    public void previous_whenAtStart_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("single");
        it.goToStart(); // cursor before first character
        it.previous(); // should fail
    }

    @Test
    public void getNextEnd_and_getPreviousStart_onEmptyString() {
        NameIterator it = new NameIterator("");
        // For an empty string the only valid cursor positions are -1 (start) and 0 (end)
        it.goToStart();
        assertEquals(0, it.getNextEnd());
        it.goToEnd();
        assertEquals(-1, it.getPreviousStart());
    }

    @Test
    public void getNextEnd_and_getPreviousStart_withSingleSegment() {
        NameIterator it = new NameIterator("segment");
        // start at -1
        assertEquals(6, it.getNextEnd()); // end of string
        it.goToEnd();
        assertEquals(0, it.getPreviousStart()); // start of the only segment
    }

    @Test
    public void nextSegmentEquals_returnsFalseWhenLengthsDiffer() {
        NameIterator it = new NameIterator("short.longer");
        assertFalse(it.nextSegmentEquals("shorter")); // different length
    }

    @Test
    public void previousSegmentEquals_returnsFalseWhenLengthsDiffer() {
        NameIterator it = new NameIterator("longer.short");
        it.goToEnd();
        assertFalse(it.previousSegmentEquals("shorter"));
    }

    @Test
    public void getNextSegment_usingStringBuilder_accumulatesCorrectly() {
        NameIterator it = new NameIterator("x.y.z");
        StringBuilder sb = new StringBuilder();
        it.getNextSegment(sb);
        assertEquals("x", sb.toString());
        it.next();
        sb.setLength(0);
        it.getNextSegment(sb);
        assertEquals("y", sb.toString());
    }

    @Test
    public void toString_whenNameIsEmpty() {
        NameIterator it = new NameIterator("");
        assertEquals("*", it.toString()); // cursor at start (-1) -> "*" + name (empty)
        it.goToEnd();
        assertEquals("*", it.toString()); // cursor at end (0) -> name + "*"
    }

    @Test
    public void getAllPreviousSegmentsWith_suffixWhenAtStart_returnsOnlySuffix() {
        NameIterator it = new NameIterator("a.b");
        it.goToStart(); // position -1
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void getAllPreviousSegmentsWhenAtStart_returnsEmptyString() {
        NameIterator it = new NameIterator("test");
        it.goToStart();
        assertEquals("", it.getAllPreviousSegments());
    }

    @Test
    public void next_intSegments_zeroDoesNotMoveCursor() {
        NameIterator it = new NameIterator("a.b");
        int before = it.getPosition();
        it.next(0);
        assertEquals(before, it.getPosition());
    }

    @Test
    public void next_intSegments_exceedsAvailableSegments_throws() {
        NameIterator it = new NameIterator("a.b");
        try {
            it.next(5);
            fail("Expected NoSuchElementException when advancing beyond the last segment");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void previousSegmentEquals_withEscapedDelimiter() {
        NameIterator it = new NameIterator("a\\.b.c");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("c"));
        it.previous();
        assertTrue(it.previousSegmentEquals("a.b"));
    }

    @Test
    public void nextSegmentEquals_withQuotedSegmentContainingEscapedQuote() {
        NameIterator it = new NameIterator("\"a\\\"b\".c");
        assertTrue(it.nextSegmentEquals("a\"b"));
        it.next();
        assertTrue(it.nextSegmentEquals("c"));
    }

    @Test
    public void getPreviousStart_and_getNextEnd_onComplexName() {
        NameIterator it = new NameIterator("\"a.b\".c\\.d.e");
        // Starting at -1
        assertEquals(5, it.getNextEnd()); // end of quoted segment "\"a.b\""
        it.next(); // move after first delimiter
        assertEquals(7, it.getPreviousStart()); // start of "c\.d"
        assertEquals(11, it.getNextEnd()); // end of "c\.d"
    }
}
