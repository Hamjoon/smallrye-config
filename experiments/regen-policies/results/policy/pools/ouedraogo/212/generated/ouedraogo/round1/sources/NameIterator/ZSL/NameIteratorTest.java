package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NameIteratorTest {

    /* ---------- Constructor validation tests ---------- */

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooLongName() {
        // Create a string longer than NameIterator.MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsInvalidPosNotAtDelimiter() {
        // Position 0 is not a delimiter in "a.b"
        new NameIterator("a.b", 0);
    }

    @Test
    public void constructorAcceptsValidDelimiterPosition() {
        // Position 1 is the '.' delimiter in "a.b"
        NameIterator it = new NameIterator("a.b", 1);
        assertEquals(1, it.getPosition());
    }

    @Test
    public void constructorStartAtEndSetsPositionToLength() {
        NameIterator it = new NameIterator("abc", true);
        assertEquals("abc".length(), it.getPosition());
    }

    @Test
    public void constructorStartAtBeginningSetsPositionToMinusOne() {
        NameIterator it = new NameIterator("abc", false);
        assertEquals(-1, it.getPosition());
    }

    /* ---------- Basic navigation tests ---------- */

    @Test
    public void goToStartAndGoToEndWork() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertEquals("one.two.three".length(), it.getPosition());
        it.goToStart();
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void hasNextAndHasPreviousReflectCursor() {
        NameIterator it = new NameIterator("a.b");
        assertFalse(it.hasPrevious());
        assertTrue(it.hasNext());

        it.goToEnd();
        assertTrue(it.hasPrevious());
        assertFalse(it.hasNext());

        it.goToStart();
        assertFalse(it.hasPrevious());
        assertTrue(it.hasNext());
    }

    @Test
    public void nextAndPreviousMoveCursorCorrectly() {
        NameIterator it = new NameIterator("first.second.third");
        // initially at start (-1)
        it.next(); // moves to end of first segment (position of first '.')
        assertEquals(5, it.getPosition()); // "first".length == 5
        it.next(); // moves to end of second segment
        assertEquals(12, it.getPosition()); // "first.second".length == 12
        it.previous(); // back to start of second segment
        assertEquals(5, it.getPosition()); // cursor now points to '.' before "second"
        it.previous(); // back to start of first segment
        assertEquals(-1, it.getPosition());
    }

    /* ---------- Segment boundary tests ---------- */

    @Test
    public void getNextEndFindsDelimiterOrStringEnd() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertEquals(5, it.getNextEnd()); // after "alpha"
        it.goToEnd(); // move to end
        it.goToStart();
        it.next(); // now at first delimiter
        assertEquals(5, it.getPosition());
        assertEquals(10, it.getNextEnd()); // after "beta"
    }

    @Test
    public void getPreviousStartFindsStartOfPreviousSegment() {
        NameIterator it = new NameIterator("x.y.z");
        // Move cursor to the end of the string
        it.goToEnd();
        // Previous start should be just after the last dot (position of 'z' start)
        assertEquals(4, it.getPreviousStart()); // "x.y." length = 4, next char index = 4
        // Move back once more
        it.previous();
        assertEquals(2, it.getPreviousStart()); // after "x."
    }

    /* ---------- Segment equality tests ---------- */

    @Test
    public void nextSegmentEqualsSimpleMatches() {
        NameIterator it = new NameIterator("hello.world");
        assertTrue(it.nextSegmentEquals("hello"));
        // after checking, cursor is unchanged
        assertEquals(-1, it.getPosition());
    }

    @Test
    public void nextSegmentEqualsSimpleMismatch() {
        NameIterator it = new NameIterator("hello.world");
        assertFalse(it.nextSegmentEquals("hell"));
        assertFalse(it.nextSegmentEquals("world"));
    }

    @Test
    public void nextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("segment1.segment2");
        String source = "xxsegment1yy";
        // compare against substring "segment1" located at offset 2, length 8
        assertTrue(it.nextSegmentEquals(source, 2, 8));
    }

    @Test
    public void previousSegmentEqualsSimpleMatches() {
        NameIterator it = new NameIterator("one.two.three");
        // Move cursor to end
        it.goToEnd();
        // previous segment is "three"
        assertTrue(it.previousSegmentEquals("three"));
        // Move back one segment
        it.previous();
        // now previous segment is "two"
        assertTrue(it.previousSegmentEquals("two"));
    }

    @Test
    public void previousSegmentEqualsMismatch() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertFalse(it.previousSegmentEquals("four"));
        // Move to middle segment and mismatch
        it.previous(); // now at end of "two"
        assertFalse(it.previousSegmentEquals("one"));
    }

    @Test
    public void previousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("abc.def");
        it.goToEnd();
        String src = "zzdefyy";
        // compare "def" at offset 2, length 3
        assertTrue(it.previousSegmentEquals(src, 2, 3));
    }

    /* ---------- Segment extraction tests ---------- */

    @Test
    public void getNextSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("first.second");
        assertEquals("first", it.getNextSegment());
        // Ensure that multiple calls do not advance the cursor
        assertEquals("first", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentReturnsCorrectString() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        assertEquals("three", it.getPreviousSegment());
        it.previous(); // move to start of "three"
        assertEquals("two", it.getPreviousSegment());
    }

    @Test
    public void getAllPreviousSegmentsWorksAtVariousPositions() {
        NameIterator it = new NameIterator("a.b.c");
        // At start
        assertEquals("", it.getAllPreviousSegments());
        // Move after first segment
        it.next();
        assertEquals("a", it.getAllPreviousSegments());
        // Move after second segment
        it.next();
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithSuffix() {
        NameIterator it = new NameIterator("p.q.r");
        // At start
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
        // After first segment
        it.next();
        assertEquals("p.suffix", it.getAllPreviousSegmentsWith("suffix"));
        // After second segment
        it.next();
        assertEquals("p.q.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    /* ---------- Quoted and escaped segment handling ---------- */

    @Test
    public void quotedSegmentIsHandledAsSingleSegment() {
        // The dot inside quotes must not split the segment
        NameIterator it = new NameIterator("alpha.\"beta.gamma\".delta");
        assertEquals("alpha", it.getNextSegment());
        assertEquals("beta.gamma", it.getNextSegment());
        assertEquals("delta", it.getNextSegment());
        // Verify equality methods respect quoting
        it.goToStart();
        assertTrue(it.nextSegmentEquals("alpha"));
        it.next(); // move to quoted segment
        assertTrue(it.nextSegmentEquals("beta.gamma"));
        it.next(); // move to last segment
        assertTrue(it.nextSegmentEquals("delta"));
    }

    @Test
    public void escapedDotIsTreatedAsLiteral() {
        // Backslash escapes the dot, making it part of the segment
        NameIterator it = new NameIterator("part1.part2\\.part3.part4");
        assertEquals("part1", it.getNextSegment());
        assertEquals("part2.part3", it.getNextSegment()); // escaped dot becomes literal
        assertEquals("part4", it.getNextSegment());
    }

    @Test
    public void escapedQuoteInsideQuotesIsHandled() {
        // Inside quotes, an escaped quote does not terminate the segment
        NameIterator it = new NameIterator("x.\"b\\\"c\".y");
        assertEquals("x", it.getNextSegment());
        assertEquals("b\"c", it.getNextSegment());
        assertEquals("y", it.getNextSegment());
    }

    /* ---------- toString and appendTo tests ---------- */

    @Test
    public void toStringShowsCursorCorrectlyAtStartMiddleEnd() {
        NameIterator it = new NameIterator("foo.bar.baz");
        // Start
        assertEquals("*foo.bar.baz", it.toString());
        // Middle (after first segment)
        it.next();
        assertEquals("foo*bar.baz", it.toString());
        // End
        it.goToEnd();
        assertEquals("foo.bar.baz*", it.toString());
    }

    @Test
    public void appendToAppendsAllPreviousSegments() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.next(); // after "alpha"
        it.next(); // after "beta"
        StringBuilder sb = new StringBuilder("prefix-");
        it.appendTo(sb);
        assertEquals("prefix-alpha.beta", sb.toString());
    }

    /* ---------- Edge cases and robustness ---------- */

    @Test
    public void emptyNameWorks() {
        NameIterator it = new NameIterator("");
        assertEquals(0, it.getPosition());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals("", it.getAllPreviousSegments());
        assertEquals("", it.getNextSegment());
        assertEquals("", it.getPreviousSegment());
        assertEquals("", it.toString()); // both start and end are same
    }

    @Test
    public void nameWithConsecutiveDelimitersCreatesEmptySegments() {
        NameIterator it = new NameIterator("a..b");
        // First segment
        assertEquals("a", it.getNextSegment());
        // Empty segment between the two dots
        assertEquals("", it.getNextSegment());
        // Last segment
        assertEquals("b", it.getNextSegment());

        // Verify equality on empty segment
        it.goToStart();
        it.next(); // move to empty segment
        assertTrue(it.nextSegmentEquals(""));
    }

    @Test
    public void nextPosThrowsWhenAtEnd() {
        NameIterator it = new NameIterator("single");
        it.goToEnd();
        try {
            // Access private nextPos via public next() which internally uses getNextEnd()
            // getNextEnd will call nextPos internally and should throw NoSuchElementException
            it.getNextEnd();
            fail("Expected NoSuchElementException");
        } catch (java.util.NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void prevPosThrowsWhenAtStart() {
        NameIterator it = new NameIterator("single");
        it.goToStart();
        try {
            it.getPreviousStart();
            fail("Expected NoSuchElementException");
        } catch (java.util.NoSuchElementException expected) {
            // expected
        }
    }
}
