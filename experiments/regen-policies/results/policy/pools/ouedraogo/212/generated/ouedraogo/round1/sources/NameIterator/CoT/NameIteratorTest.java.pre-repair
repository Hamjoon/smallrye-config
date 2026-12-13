package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NameIterator}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public constructors and methods</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge cases such as empty strings, quoted segments, escaped delimiters</li>
 *   <li>Exception handling (illegal arguments, NoSuchElementException)</li>
 * </ul>
 */
public class NameIteratorTest {

    /* -------------------------------------------------------
     *  PUBLIC CONSTRUCTORS
     * ------------------------------------------------------- */
    @Test
    public void constructor_simpleName_initialisesAtStart() {
        NameIterator it = new NameIterator("foo.bar");
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void constructor_startAtEnd_true_positionsAtEnd() {
        NameIterator it = new NameIterator("foo.bar", true);
        assertEquals("foo.bar".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void constructor_startAtEnd_false_positionsAtStart() {
        NameIterator it = new NameIterator("foo.bar", false);
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void constructor_withExplicitPosition_validDelimiter() {
        NameIterator it = new NameIterator("a.b.c", 1); // position on '.'
        assertEquals(1, it.getPosition());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nameTooLong_throwsException() {
        // MAX_LENGTH = 2048, create 2049 chars
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('x');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidPos_notAtDelimiter_throwsException() {
        // Position 0 is not a delimiter for "a.b"
        new NameIterator("a.b", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativePosOtherThanMinusOne_throwsException() {
        new NameIterator("a.b", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_posGreaterThanLength_throwsException() {
        new NameIterator("a.b", 10);
    }

    /* -------------------------------------------------------
     *  BASIC NAVIGATION (goToStart / goToEnd / hasNext / hasPrevious)
     * ------------------------------------------------------- */
    @Test
    public void goToEnd_movesCursorToEnd() {
        NameIterator it = new NameIterator("one.two");
        it.goToEnd();
        assertEquals("one.two".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void goToStart_movesCursorToStart() {
        NameIterator it = new NameIterator("one.two");
        it.goToEnd();
        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    /* -------------------------------------------------------
     *  SEGMENT BOUNDARIES
     * ------------------------------------------------------- */
    @Test
    public void getNextEnd_simpleSegment() {
        NameIterator it = new NameIterator("first.second");
        assertEquals(5, it.getNextEnd()); // position of '.' after "first"
    }

    @Test
    public void getPreviousStart_simpleSegment() {
        NameIterator it = new NameIterator("first.second");
        it.goToEnd(); // cursor at end
        assertEquals(6, it.getPreviousStart()); // start index of "second"
    }

    @Test
    public void getNextEnd_atEnd_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("a.b", true);
        try {
            it.getNextEnd();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // ok
        }
    }

    @Test
    public void getPreviousStart_atStart_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("a.b");
        try {
            it.getPreviousStart();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // ok
        }
    }

    /* -------------------------------------------------------
     *  NEXT / PREVIOUS SEGMENT EQUALITY
     * ------------------------------------------------------- */
    @Test
    public void nextSegmentEquals_exactMatch() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // cursor at start, first next segment is "alpha"
        assertTrue(it.nextSegmentEquals("alpha"));
        // move to after first segment
        it.next();
        // now next segment is "beta"
        assertTrue(it.nextSegmentEquals("beta"));
    }

    @Test
    public void nextSegmentEquals_partialMatchFails() {
        NameIterator it = new NameIterator("alpha.beta");
        assertFalse(it.nextSegmentEquals("alph"));
    }

    @Test
    public void nextSegmentEquals_withOffsetAndLength() {
        NameIterator it = new NameIterator("hello.world");
        String other = "xxhello";
        // compare only the "hello" part (offset 2, len 5)
        assertTrue(it.nextSegmentEquals(other, 2, 5));
    }

    @Test
    public void previousSegmentEquals_exactMatch() {
        NameIterator it = new NameIterator("first.second.third");
        it.goToEnd(); // cursor after "third"
        assertTrue(it.previousSegmentEquals("third"));
        it.previous(); // now cursor after "second"
        assertTrue(it.previousSegmentEquals("second"));
    }

    @Test
    public void previousSegmentEquals_withOffsetAndLength() {
        NameIterator it = new NameIterator("abc.def");
        it.goToEnd();
        String other = "XXdefYY";
        // compare "def" inside other (offset 2, len 3)
        assertTrue(it.previousSegmentEquals(other, 2, 3));
    }

    @Test
    public void previousSegmentEquals_mismatchReturnsFalse() {
        NameIterator it = new NameIterator("one.two");
        it.goToEnd();
        assertFalse(it.previousSegmentEquals("three"));
    }

    /* -------------------------------------------------------
     *  GET NEXT / PREVIOUS SEGMENT STRING
     * ------------------------------------------------------- */
    @Test
    public void getNextSegment_simple() {
        NameIterator it = new NameIterator("one.two.three");
        assertEquals("one", it.getNextSegment());
        it.next(); // skip "one."
        assertEquals("two", it.getNextSegment());
    }

    @Test
    public void getNextSegment_withStringBuilder() {
        NameIterator it = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("prefix-");
        it.getNextSegment(sb);
        assertEquals("prefix-a", sb.toString());
    }

    @Test
    public void getPreviousSegment_simple() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd();
        assertEquals("c", it.getPreviousSegment());
        it.previous();
        assertEquals("b", it.getPreviousSegment());
    }

    @Test
    public void getPreviousSegment_handlesEscapedDot() {
        // The segment is \"a\\.b\" (literal a.b inside quotes)
        NameIterator it = new NameIterator("\"a\\.b\".c");
        it.goToEnd(); // after "c"
        assertEquals("c", it.getPreviousSegment());
        it.previous(); // now at the quoted segment
        assertEquals("a\\.b", it.getPreviousSegment()); // escaped dot stays escaped
    }

    /* -------------------------------------------------------
     *  QUOTED SEGMENTS & ESCAPING
     * ------------------------------------------------------- */
    @Test
    public void nextSegmentEquals_quotedSegmentContainingDot() {
        NameIterator it = new NameIterator("\"foo.bar\".baz");
        assertTrue(it.nextSegmentEquals("foo.bar"));
        it.next(); // move past quoted segment
        assertTrue(it.nextSegmentEquals("baz"));
    }

    @Test
    public void getNextSegment_quotedSegmentPreservesQuotes() {
        NameIterator it = new NameIterator("\"x.y\".z");
        assertEquals("x.y", it.getNextSegment()); // quotes are stripped by parsing logic
    }

    @Test
    public void previousSegmentEquals_quotedSegmentContainingEscapedQuote() {
        NameIterator it = new NameIterator("\"ab\\\"c\".d");
        it.goToEnd();
        assertTrue(it.previousSegmentEquals("ab\"c"));
    }

    /* -------------------------------------------------------
     *  ALL PREVIOUS SEGMENTS
     * ------------------------------------------------------- */
    @Test
    public void getAllPreviousSegments_fromStart_returnsEmptyString() {
        NameIterator it = new NameIterator("one.two");
        assertEquals("", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegments_midString() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one."
        assertEquals("one", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWith_suffixAppended() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // after "a."
        assertEquals("a.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    @Test
    public void getAllPreviousSegmentsWith_atStart_returnsOnlySuffix() {
        NameIterator it = new NameIterator("x.y");
        assertEquals("only", it.getAllPreviousSegmentsWith("only"));
    }

    /* -------------------------------------------------------
     *  ITERATION HELPERS (hasNext / hasPrevious / next / previous)
     * ------------------------------------------------------- */
    @Test
    public void hasNext_and_hasPrevious_behaveCorrectly() {
        NameIterator it = new NameIterator("p.q");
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
        NameIterator it = new NameIterator("first.second");
        it.next(); // should land on delimiter after "first"
        assertEquals(5, it.getPosition()); // position of '.'
        // after calling next again we should be after the second segment
        it.next();
        assertEquals("first.second".length(), it.getPosition());
    }

    @Test
    public void previous_movesCursorToStartOfCurrentSegmentMinusOne() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd(); // after "c"
        it.previous(); // should land before "c"
        assertEquals(4, it.getPosition()); // index of '.' before "c"
        it.previous(); // now before "b"
        assertEquals(2, it.getPosition()); // index of '.' before "b"
    }

    /* -------------------------------------------------------
     *  TO_STRING REPRESENTATION
     * ------------------------------------------------------- */
    @Test
    public void toString_atStartShowsLeadingAsterisk() {
        NameIterator it = new NameIterator("alpha.beta");
        assertEquals("*alpha.beta", it.toString());
    }

    @Test
    public void toString_atEndShowsTrailingAsterisk() {
        NameIterator it = new NameIterator("alpha.beta", true);
        assertEquals("alpha.beta*", it.toString());
    }

    @Test
    public void toString_middleShowsAsteriskInside() {
        NameIterator it = new NameIterator("alpha.beta");
        it.next(); // after "alpha."
        assertEquals("alpha*beta", it.toString());
    }

    /* -------------------------------------------------------
     *  APPEND TO STRINGBUILDER
     * ------------------------------------------------------- */
    @Test
    public void appendTo_appendsAllPreviousSegments() {
        NameIterator it = new NameIterator("one.two.three");
        it.next(); // after "one."
        StringBuilder sb = new StringBuilder("prefix:");
        it.appendTo(sb);
        assertEquals("prefix:one", sb.toString());
    }

    /* -------------------------------------------------------
     *  EDGE CASES - Empty name and single‑segment name
     * ------------------------------------------------------- */
    @Test
    public void emptyName_behaviour() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getPosition()); // empty string length == 0
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious()); // position == 0 > -1
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getNextSegment());
        assertEquals("", it.getPreviousSegment());
        assertEquals("*", it.toString());
    }

    @Test
    public void singleSegment_noDelimiters() {
        NameIterator it = new NameIterator("solo");
        assertEquals(4, it.getNextEnd()); // end of string
        assertTrue(it.nextSegmentEquals("solo"));
        assertEquals("solo", it.getNextSegment());
        assertEquals("solo", it.getPreviousSegment());
        assertEquals("solo", it.getAllPreviousSegmentsWith("suffix"));
    }

    /* -------------------------------------------------------
     *  INTERNAL STATE INVARIANTS (reflected via public API)
     * ------------------------------------------------------- */
    @Test
    public void getName_returnsOriginalString() {
        String name = "a.b.c";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }
}
