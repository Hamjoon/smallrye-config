package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class NameIteratorTest {

    // -----------------------------------------------------------------------
    // Constructor validation
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullName() {
        new NameIterator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooLongName() {
        // Build a string longer than MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        new NameIterator(sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsInvalidPosNotAtDelimiter() {
        // Position 1 is not a '.' delimiter in "ab.c"
        new NameIterator("ab.c", 1);
    }

    @Test
    public void constructorAcceptsValidDelimiterPos() {
        // Position 2 is the '.' delimiter in "ab.c"
        NameIterator it = new NameIterator("ab.c", 2);
        assertEquals(2, it.getPosition());
    }

    @Test
    public void startAtEndConstructorPositionsAtEnd() {
        NameIterator it = new NameIterator("foo.bar", true);
        assertEquals("foo.bar".length(), it.getPosition());
        assertTrue(it.isEndOfString(it.initIteration()));
    }

    // -----------------------------------------------------------------------
    // Basic navigation helpers
    // -----------------------------------------------------------------------
    @Test
    public void goToStartAndEndWork() {
        NameIterator it = new NameIterator("a.b");
        it.goToEnd();
        assertEquals(3, it.getPosition());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        it.goToStart();
        assertEquals(-1, it.getPosition());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void hasNextAndHasPreviousReflectCursor() {
        NameIterator it = new NameIterator("abc");
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        it.next(); // move to end of first segment ("abc")
        assertFalse(it.hasNext()); // now at end of string
        assertTrue(it.hasPrevious());
    }

    // -----------------------------------------------------------------------
    // Segment boundary calculations
    // -----------------------------------------------------------------------
    @Test
    public void getNextEndFindsSegmentEnd() {
        NameIterator it = new NameIterator("foo.bar");
        // cursor at -1, next segment is "foo"
        assertEquals(3, it.getNextEnd());
        it.next(); // move to after "foo"
        assertEquals(7, it.getNextEnd()); // next segment "bar"
    }

    @Test
    public void getPreviousStartFindsSegmentStart() {
        NameIterator it = new NameIterator("foo.bar", true); // positioned at end
        // previous segment is "bar"
        assertEquals(4, it.getPreviousStart()); // start index of "bar"
        it.previous(); // move cursor before "bar"
        assertEquals(0, it.getPreviousStart()); // start index of "foo"
    }

    // -----------------------------------------------------------------------
    // Segment extraction
    // -----------------------------------------------------------------------
    @Test
    public void getNextSegmentSimple() {
        NameIterator it = new NameIterator("one.two.three");
        assertEquals("one", it.getNextSegment());
        it.next(); // move after first segment
        assertEquals("two", it.getNextSegment());
        it.next();
        assertEquals("three", it.getNextSegment());
    }

    @Test
    public void getPreviousSegmentSimple() {
        NameIterator it = new NameIterator("one.two.three", true); // at end
        assertEquals("three", it.getPreviousSegment());
        it.previous(); // move before "three"
        assertEquals("two", it.getPreviousSegment());
        it.previous();
        assertEquals("one", it.getPreviousSegment());
    }

    @Test
    public void getAllPreviousSegmentsWorks() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("", it.getAllPreviousSegments()); // at start
        it.next(); // after "a"
        assertEquals("a", it.getAllPreviousSegments());
        it.next(); // after "b"
        assertEquals("a.b", it.getAllPreviousSegments());
    }

    @Test
    public void getAllPreviousSegmentsWithSuffixWorks() {
        NameIterator it = new NameIterator("x.y");
        assertEquals("suffix", it.getAllPreviousSegmentsWith("suffix"));
        it.next(); // after "x"
        assertEquals("x.suffix", it.getAllPreviousSegmentsWith("suffix"));
    }

    // -----------------------------------------------------------------------
    // Equality checks (including quoted and escaped characters)
    // -----------------------------------------------------------------------
    @Test
    public void nextSegmentEqualsSimple() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue(it.nextSegmentEquals("alpha"));
        it.next();
        assertTrue(it.nextSegmentEquals("beta"));
        it.next();
        assertTrue(it.nextSegmentEquals("gamma"));
    }

    @Test
    public void nextSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("hello.world");
        String src = "xxxxhelloyyyy";
        // compare substring "hello" inside src
        assertTrue(it.nextSegmentEquals(src, 4, 5));
    }

    @Test
    public void nextSegmentEqualsHandlesQuotesAndEscapes() {
        // Segment contains a quoted dot and escaped quote
        NameIterator it = new NameIterator("first.\"sec\\.ond\".third");
        // The second segment should be sec.ond (dot inside quotes, backslash escaped)
        assertTrue(it.nextSegmentEquals("first"));
        it.next(); // move to quoted segment
        assertTrue(it.nextSegmentEquals("sec.ond"));
        it.next(); // move to third
        assertTrue(it.nextSegmentEquals("third"));
    }

    @Test
    public void previousSegmentEqualsSimple() {
        NameIterator it = new NameIterator("one.two.three", true);
        assertTrue(it.previousSegmentEquals("three"));
        it.previous();
        assertTrue(it.previousSegmentEquals("two"));
        it.previous();
        assertTrue(it.previousSegmentEquals("one"));
    }

    @Test
    public void previousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("a.b.c", true);
        String src = "xyzabc";
        // compare substring "abc" (offset 3, length 3) with last segment "c"
        assertTrue(it.previousSegmentEquals(src, 3, 1));
    }

    @Test
    public void previousSegmentEqualsHandlesQuotesAndEscapes() {
        NameIterator it = new NameIterator("first.\"sec\\\\.ond\".third", true);
        // The quoted segment contains escaped backslash and dot
        assertTrue(it.previousSegmentEquals("third"));
        it.previous(); // now at quoted segment
        assertTrue(it.previousSegmentEquals("sec\\.ond"));
        it.previous();
        assertTrue(it.previousSegmentEquals("first"));
    }

    // -----------------------------------------------------------------------
    // toString representation
    // -----------------------------------------------------------------------
    @Test
    public void toStringShowsCursorCorrectly() {
        NameIterator it = new NameIterator("abc.def");
        assertEquals("*abc.def", it.toString()); // start

        it.next(); // after "abc"
        assertEquals("abc*def", it.toString());

        it.next(); // after "def" (end)
        assertEquals("abc.def*", it.toString());
    }

    // -----------------------------------------------------------------------
    // appendTo
    // -----------------------------------------------------------------------
    @Test
    public void appendToAppendsAllPreviousSegments() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.next(); // after "alpha"
        it.next(); // after "beta"
        StringBuilder sb = new StringBuilder("prefix:");
        it.appendTo(sb);
        assertEquals("prefix:alpha.beta", sb.toString());
    }

    // -----------------------------------------------------------------------
    // next() and previous() movement
    // -----------------------------------------------------------------------
    @Test
    public void nextAndPreviousAdvanceCorrectly() {
        NameIterator it = new NameIterator("x.y.z");
        it.next(); // after "x"
        assertEquals(1, it.getPosition()); // cursor at delimiter '.'
        it.next(); // after "y"
        assertEquals(3, it.getPosition());
        it.previous(); // move back before "y"
        assertEquals(1, it.getPosition());
        it.previous(); // move back before "x"
        assertEquals(-1, it.getPosition());
    }

    // -----------------------------------------------------------------------
    // Edge cases with escaped delimiters
    // -----------------------------------------------------------------------
    @Test
    public void escapedDotIsNotTreatedAsDelimiter() {
        NameIterator it = new NameIterator("a\\.b.c");
        // The first segment is "a\\.b" (the dot is escaped)
        assertTrue(it.nextSegmentEquals("a.b"));
        it.next();
        assertTrue(it.nextSegmentEquals("c"));
    }

    @Test
    public void backslashEscapedQuoteInsideQuotes() {
        NameIterator it = new NameIterator("\"a\\\"b\".c");
        // First segment should be a"b (quote escaped inside quotes)
        assertTrue(it.nextSegmentEquals("a\"b"));
        it.next();
        assertTrue(it.nextSegmentEquals("c"));
    }

    // -----------------------------------------------------------------------
    // Exception handling for nextPos / prevPos when at bounds
    // -----------------------------------------------------------------------
    @Test(expected = NoSuchElementException.class)
    public void nextPosThrowsWhenAtEnd() {
        NameIterator it = new NameIterator("single", true);
        // Directly invoke private nextPos via public next()
        it.next(); // should attempt to move beyond end and throw
    }

    @Test(expected = NoSuchElementException.class)
    public void prevPosThrowsWhenAtStart() {
        NameIterator it = new NameIterator("single");
        // Directly invoke private prevPos via public previous()
        it.previous(); // should attempt to move before start and throw
    }

    // -----------------------------------------------------------------------
    // Helper to expose private initIteration for internal checks (via reflection)
    // -----------------------------------------------------------------------
    private int initIteration(NameIterator it) throws Exception {
        java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("initIteration");
        m.setAccessible(true);
        return (int) m.invoke(it);
    }

    private boolean isEndOfString(NameIterator it, int cookie) throws Exception {
        java.lang.reflect.Method m = NameIterator.class.getDeclaredMethod("isEndOfString", int.class);
        m.setAccessible(true);
        return (boolean) m.invoke(it, cookie);
    }

    @Test
    public void internalStateMethodsBehaveConsistently() throws Exception {
        NameIterator it = new NameIterator("a.b");
        int startCookie = initIteration(it);
        assertFalse(isEndOfString(it, startCookie));

        it.goToEnd();
        int endCookie = initIteration(it);
        assertTrue(isEndOfString(it, endCookie));
    }
}
