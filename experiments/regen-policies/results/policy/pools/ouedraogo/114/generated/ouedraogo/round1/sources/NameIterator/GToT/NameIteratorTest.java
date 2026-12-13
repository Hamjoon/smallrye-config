package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NameIterator}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors and methods (basic behaviour)</li>
 *   <li>Edge cases such as empty names, quoted segments, escaped delimiters</li>
 *   <li>Exception handling for illegal arguments and iterator bounds</li>
 * </ul>
 */
public class NameIteratorTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                      */
    /* ---------------------------------------------------------------------- */

    private static String longString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        return sb.toString();
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorSetsPositionToStart() {
        NameIterator it = new NameIterator("a.b");
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasPrevious());
        assertTrue(it.hasNext());
    }

    @Test
    public void testStartAtEndConstructor() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertEquals("a.b.c".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    @Test
    public void testConstructorWithExplicitPosition() {
        // Position must be -1, length, or a '.' delimiter
        NameIterator it = new NameIterator("alpha.beta.gamma", 5); // '.' after "alpha"
        assertEquals(5, it.getPosition());
    }

    @Test
    public void testConstructorInvalidPositionThrows() {
        try {
            new NameIterator("alpha.beta", 2); // not -1, not len, not '.'
            fail("Expected IllegalArgumentException for invalid position");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testConstructorNullNameThrows() {
        try {
            new NameIterator(null);
            fail("Expected NullPointerException for null name");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testConstructorTooLongNameThrows() {
        String tooLong = longString(NameIterator.MAX_LENGTH + 1);
        try {
            new NameIterator(tooLong);
            fail("Expected IllegalArgumentException for name longer than MAX_LENGTH");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testConstructorExactMaxLengthAllowed() {
        String exact = longString(NameIterator.MAX_LENGTH);
        NameIterator it = new NameIterator(exact);
        assertEquals(-1, it.getPosition());
        assertEquals(exact, it.getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  Navigation (goToStart / goToEnd)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGoToEndAndGoToStart() {
        NameIterator it = new NameIterator("segment1.segment2");
        it.goToEnd();
        assertEquals("segment1.segment2".length(), it.getPosition());
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic cursor queries                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHasNextHasPrevious() {
        NameIterator it = new NameIterator("x.y");
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToEnd();
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToStart();
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    /* ---------------------------------------------------------------------- */
    /*  next() / previous() – normal movement                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNextAndPreviousMovement() {
        NameIterator it = new NameIterator("a.b.c");
        // initial position -1 (before first character)
        it.next(); // should move to the end of "a"
        assertEquals(1, it.getPosition()); // position of the '.' delimiter
        it.previous(); // move back to start of "a"
        assertEquals(0, it.getPosition()); // first character index
    }

    @Test
    public void testNextAtEndThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("single", true); // positioned at end
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() at end");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testPreviousAtStartThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("single"); // positioned at start (-1)
        try {
            it.previous();
            fail("Expected NoSuchElementException when calling previous() at start");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Segment extraction helpers                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetNextSegmentSimple() {
        NameIterator it = new NameIterator("first.second.third");
        assertEquals("first", it.getNextSegment());
        it.next(); // move cursor after first segment
        assertEquals("second", it.getNextSegment());
    }

    @Test
    public void testGetPreviousSegmentSimple() {
        NameIterator it = new NameIterator("one.two.three", true); // start at end
        it.previous(); // move to start of "three"
        assertEquals("three", it.getPreviousSegment());
        it.previous(); // move to start of "two"
        assertEquals("two", it.getPreviousSegment());
    }

    @Test
    public void testGetAllPreviousSegments() {
        NameIterator it = new NameIterator("a.b.c");
        it.next(); // after "a"
        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffix() {
        NameIterator it = new NameIterator("alpha.beta");
        it.next(); // after "alpha"
        String result = it.getAllPreviousSegmentsWith("suffix");
        assertEquals("alpha.suffix", result);
    }

    @Test
    public void testGetAllPreviousSegmentsWhenAtStartReturnsEmpty() {
        NameIterator it = new NameIterator("nothing");
        assertEquals("", it.getAllPreviousSegments());
    }

    @Test
    public void testGetAllPreviousSegmentsWithSuffixWhenAtStart() {
        NameIterator it = new NameIterator("nothing");
        assertEquals("mySuffix", it.getAllPreviousSegmentsWith("mySuffix"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Segment equality checks                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNextSegmentEqualsExactMatch() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo"));
        it.next(); // move past first segment
        assertTrue(it.nextSegmentEquals("bar"));
    }

    @Test
    public void testNextSegmentEqualsMismatch() {
        NameIterator it = new NameIterator("foo.bar");
        assertFalse(it.nextSegmentEquals("baz"));
    }

    @Test
    public void testNextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("abcdefgh");
        // compare against substring "cde"
        assertTrue(it.nextSegmentEquals("xxcdezz", 2, 3));
    }

    @Test
    public void testPreviousSegmentEqualsExactMatch() {
        NameIterator it = new NameIterator("one.two.three", true);
        it.previous(); // now at start of "three"
        assertTrue(it.previousSegmentEquals("three"));
        it.previous(); // at start of "two"
        assertTrue(it.previousSegmentEquals("two"));
    }

    @Test
    public void testPreviousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("abcXYZdef", true);
        it.previous(); // at "def"
        assertTrue(it.previousSegmentEquals("123XYZ456", 3, 3)); // compare "XYZ"
    }

    /* ---------------------------------------------------------------------- */
    /*  Quoted segments and escaped delimiters                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testQuotedSegmentContainsDot() {
        // The segment "quoted.part" is inside quotes, so the dot is not a delimiter
        NameIterator it = new NameIterator("\"quoted.part\".after");
        assertEquals("quoted.part", it.getNextSegment());
        it.next(); // move past quoted segment
        assertEquals("after", it.getNextSegment());
    }

    @Test
    public void testEscapedDotIsNotADelimiter() {
        NameIterator it = new NameIterator("segment1\\.stillsegment1.segment2");
        // The escaped dot is treated as a normal character
        assertEquals("segment1.stillsegment1", it.getNextSegment());
        it.next();
        assertEquals("segment2", it.getNextSegment());
    }

    @Test
    public void testNextSegmentEqualsWithQuotedSegment() {
        NameIterator it = new NameIterator("pre.\"inner.segment\".post");
        assertTrue(it.nextSegmentEquals("pre"));
        it.next(); // move to quoted segment
        assertTrue(it.nextSegmentEquals("inner.segment"));
    }

    @Test
    public void testPreviousSegmentEqualsWithEscapedDot() {
        NameIterator it = new NameIterator("first.second\\.part.third", true);
        it.previous(); // at "third"
        assertTrue(it.previousSegmentEquals("third"));
        it.previous(); // at escaped segment "second.part"
        assertTrue(it.previousSegmentEquals("second.part"));
    }

    /* ---------------------------------------------------------------------- */
    /*  toString representation                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringAtStart() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("*a.b.c", it.toString());
    }

    @Test
    public void testToStringAtEnd() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertEquals("a.b.c*", it.toString());
    }

    @Test
    public void testToStringInMiddle() {
        NameIterator it = new NameIterator("abcde");
        it.next(); // after first segment (which is whole string because no dot)
        // Since there is no delimiter, next() moves to end, but we can set manually:
        it = new NameIterator("abcde");
        // set position to 2 (middle of the string) using the int‑pos constructor
        it = new NameIterator("abcde", 2);
        assertEquals("ab*de", it.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  appendTo – building a StringBuilder                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAppendToBuilder() {
        NameIterator it = new NameIterator("segment1.segment2.segment3");
        it.next(); // after first segment
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-segment1", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  Empty name edge case                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEmptyNameBehavior() {
        NameIterator it = new NameIterator("");
        assertEquals(-1, it.getPosition());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getNextSegment());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("*", it.toString()); // start (*) + empty name
    }

    /* ---------------------------------------------------------------------- */
    /*  Miscellaneous getters                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetNameReturnsOriginal() {
        String name = "my.name";
        NameIterator it = new NameIterator(name);
        assertEquals(name, it.getName());
    }
}
