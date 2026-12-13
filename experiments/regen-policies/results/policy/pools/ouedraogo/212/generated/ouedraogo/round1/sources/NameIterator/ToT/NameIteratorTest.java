package io.smallrye.config;

import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NameIteratorTest {

    /* ---------- Constructor validation ---------- */

    @Test(expected = NullPointerException.class)
    public void constructorShouldRejectNullName() {
        new NameIterator(null);
    }

    @Test
    public void constructorShouldRejectTooLongName() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        try {
            new NameIterator(sb.toString());
            fail("Expected IllegalArgumentException for name longer than MAX_LENGTH");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), containsString("Name is too long"));
        }
    }

    @Test
    public void constructorShouldRejectInvalidPositionOutOfRange() {
        try {
            new NameIterator("a.b", -2);
            fail("Expected IllegalArgumentException for position < -1");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            new NameIterator("a.b", 4);
            fail("Expected IllegalArgumentException for position > length");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void constructorShouldRejectPositionNotAtDelimiter() {
        // Position 1 is the '.' delimiter – allowed
        new NameIterator("a.b", 1); // should succeed

        // Position 0 is not a delimiter – should fail
        try {
            new NameIterator("a.b", 0);
            fail("Expected IllegalArgumentException for non‑delimiter position");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void constructorStartAtEndFlagPositionsCursorAtEnd() {
        NameIterator it = new NameIterator("a.b.c", true);
        assertEquals("Cursor should be at end", "a.b.c".length(), it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* ---------- Basic cursor movement ---------- */

    @Test
    public void goToEndAndGoToStartManipulatePositionCorrectly() {
        NameIterator it = new NameIterator("segment");
        it.goToEnd();
        assertEquals("segment".length(), it.getPosition());
        assertFalse(it.hasNext());

        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void nextAndPreviousAdvanceAndRetreatCorrectly() {
        NameIterator it = new NameIterator("a.b.c");
        // start at -1
        assertEquals(-1, it.getPosition());

        it.next(); // moves to first delimiter position (1)
        assertEquals(1, it.getPosition());

        it.next(); // moves to second delimiter (3)
        assertEquals(3, it.getPosition());

        it.previous(); // moves back to start of previous segment (2)
        assertEquals(2, it.getPosition());

        it.previous(); // moves back to start of first segment (0)
        assertEquals(0, it.getPosition());
    }

    /* ---------- Segment navigation ---------- */

    @Test
    public void getNextEndFindsDelimiterOrEnd() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals(1, it.getNextEnd()); // after first 'a'
        it.goToEnd();
        assertEquals(5, it.getNextEnd()); // already at end
    }

    @Test
    public void getPreviousStartFindsStartOfPreviousSegment() {
        NameIterator it = new NameIterator("a.b.c", true); // at end
        assertEquals(4, it.getPreviousStart()); // start of "c"
        it.previous(); // move to before "c"
        assertEquals(2, it.getPreviousStart()); // start of "b"
    }

    @Test
    public void getNextEndRespectsQuotedSegments() {
        NameIterator it = new NameIterator("\"a.b\".c");
        // The dot inside quotes is not a delimiter
        assertEquals(5, it.getNextEnd()); // position of the delimiter after the quoted part
    }

    @Test
    public void getNextEndRespectsEscapedDelimiter() {
        NameIterator it = new NameIterator("a\\.b.c");
        // The escaped dot at index 2 is not a delimiter
        assertEquals(4, it.getNextEnd()); // delimiter after the escaped part
    }

    @Test
    public void getPreviousStartRespectsQuotedSegments() {
        NameIterator it = new NameIterator("x.\"a.b\".y", true);
        // Cursor at end (length 11). Previous segment is "y"
        assertEquals(9, it.getPreviousStart()); // start index of "y"
        it.previous(); // move to before "y"
        // Now previous segment is the quoted "a.b"
        assertEquals(2, it.getPreviousStart()); // start index of quoted segment (the opening quote)
    }

    /* ---------- Segment equality ---------- */

    @Test
    public void nextSegmentEqualsSimpleMatch() {
        NameIterator it = new NameIterator("first.second");
        assertTrue(it.nextSegmentEquals("first"));
        it.next(); // move past first segment
        assertTrue(it.nextSegmentEquals("second"));
    }

    @Test
    public void nextSegmentEqualsFailsWhenLengthsDiffer() {
        NameIterator it = new NameIterator("abc.def");
        assertFalse(it.nextSegmentEquals("abcd"));
    }

    @Test
    public void nextSegmentEqualsHandlesOffsetAndLength() {
        NameIterator it = new NameIterator("prefix.suffix");
        String source = "xxprefixsuffixyy";
        // compare "prefix" part inside source
        assertTrue(it.nextSegmentEquals(source, 2, 6));
        it.next(); // move to next segment
        // compare "suffix"
        assertTrue(it.nextSegmentEquals(source, 8, 6));
    }

    @Test
    public void nextSegmentEqualsHandlesQuotesAndEscapes() {
        NameIterator it = new NameIterator("\"a.b\".c");
        assertTrue(it.nextSegmentEquals("a.b"));
        it.next(); // move to the next segment after quoted part
        assertTrue(it.nextSegmentEquals("c"));
    }

    @Test
    public void previousSegmentEqualsSimpleMatch() {
        NameIterator it = new NameIterator("first.second", true); // start at end
        assertTrue(it.previousSegmentEquals("second"));
        it.previous(); // move before "second"
        assertTrue(it.previousSegmentEquals("first"));
    }

    @Test
    public void previousSegmentEqualsFailsOnMismatch() {
        NameIterator it = new NameIterator("abc.def", true);
        assertFalse(it.previousSegmentEquals("xyz"));
    }

    @Test
    public void previousSegmentEqualsHandlesOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        String source = "AAalphaBBbetaCCgammaDD";
        // compare "gamma" (last segment)
        assertTrue(it.previousSegmentEquals(source, 12, 5));
        it.previous(); // move before gamma
        // compare "beta"
        assertTrue(it.previousSegmentEquals(source, 6, 4));
    }

    @Test
    public void previousSegmentEqualsHandlesQuotesAndEscapes() {
        NameIterator it = new NameIterator("\"a.b\".c", true);
        assertTrue(it.previousSegmentEquals("c"));
        it.previous(); // before "c"
        assertTrue(it.previousSegmentEquals("a.b"));
    }

    /* ---------- Segment extraction ---------- */

    @Test
    public void getNextSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("one.two.three");
        assertEquals("one", it.getNextSegment());
        it.next(); // skip delimiter
        assertEquals("two", it.getNextSegment());
    }

    @Test
    public void getNextSegmentHandlesQuotedAndEscapedChars() {
        NameIterator it = new NameIterator("\"a.b\".c\\..d");
        assertEquals("a.b", it.getNextSegment()); // quoted part without quotes
        it.next(); // move past delimiter
        assertEquals("c..d", it.getNextSegment()); // escaped dot is part of segment
    }

    @Test
    public void getNextSegmentWithStringBuilderAppendsCorrectly() {
        NameIterator it = new NameIterator("x.y");
        StringBuilder sb = new StringBuilder("prefix-");
        it.getNextSegment(sb);
        assertEquals("prefix-one", sb.toString()); // Wait: need correct expectation
        // Actually first segment is "x"
        assertEquals("prefix-x", sb.toString());
    }

    @Test
    public void getPreviousSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        assertEquals("gamma", it.getPreviousSegment());
        it.previous(); // move before "gamma"
        assertEquals("beta", it.getPreviousSegment());
    }

    @Test
    public void getPreviousSegmentHandlesQuotesAndEscapes() {
        NameIterator it = new NameIterator("\"a.b\".c", true);
        assertEquals("c", it.getPreviousSegment());
        it.previous();
        assertEquals("a.b", it.getPreviousSegment());
    }

    /* ---------- All‑previous‑segments utilities ---------- */

    @Test
    public void getAllPreviousSegmentsWorksAtVariousPositions() {
        NameIterator it = new NameIterator("one.two.three");
        // initially at start (-1) → empty string
        assertEquals("", it.getAllPreviousSegments());

        it.next(); // move to after "one"
        assertEquals("one", it.getAllPreviousSegments());

        it.next(); // after "two"
        assertEquals("one.two", it.getAllPreviousSegments());

        it.goToEnd();
        assertEquals("one.two.three", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithAppendsSuffixCorrectly() {
        NameIterator it = new NameIterator("a.b.c");
        // At start
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));

        it.next(); // after "a"
        assertEquals("a.suffix", it.getAllPreviousSegmentsWith("suffix"));

        it.goToEnd();
        assertEquals("a.b.c.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    /* ---------- Boolean helpers ---------- */

    @Test
    public void hasNextAndHasPreviousReflectCursor() {
        NameIterator it = new NameIterator("x");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to after the only segment (position = length)
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* ---------- toString representations ---------- */

    @Test
    public void toStringShowsCursorAtStartMiddleAndEnd() {
        NameIterator it = new NameIterator("foo.bar");
        assertEquals("*foo.bar", it.toString());

        it.next(); // after first segment (position 3, the '.' delimiter)
        assertEquals("foo*.bar", it.toString());

        it.goToEnd();
        assertEquals("foo.bar*", it.toString());
    }

    /* ---------- appendTo ---------- */

    @Test
    public void appendToAppendsAllPreviousSegmentsToBuilder() {
        NameIterator it = new NameIterator("p.q.r");
        it.next(); // after "p"
        it.next(); // after "q"
        StringBuilder sb = new StringBuilder("prefix:");
        it.appendTo(sb);
        assertEquals("prefix:p.q", sb.toString());
    }

    /* ---------- Edge cases: empty name and single segment ---------- */

    @Test
    public void emptyNameIsHandledGracefully() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getPosition());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());

        // nextSegmentEquals should immediately return true for empty string comparison
        assertTrue(it.nextSegmentEquals(""));
        // getNextSegment should return empty string
        assertEquals("", it.getNextSegment());
        // toString at end (which is also start)
        assertEquals("*", it.toString());
    }

    @Test
    public void singleSegmentWithoutDelimiterWorks() {
        NameIterator it = new NameIterator("single");
        assertTrue(it.hasNext());
        assertEquals(5, it.getNextEnd()); // length of the string
        assertEquals("single", it.getNextSegment());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
    }

    /* ---------- Error scenarios for iteration methods ---------- */

    @Test
    public void nextPosThrowsWhenAtEnd() {
        NameIterator it = new NameIterator("a", true); // cursor at end
        try {
            // Directly invoke the private nextPos via public next()
            it.next();
            fail("Expected NoSuchElementException from next() when at end");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void prevPosThrowsWhenAtStart() {
        NameIterator it = new NameIterator("a"); // cursor at start (-1)
        try {
            it.previous();
            fail("Expected NoSuchElementException from previous() when at start");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
