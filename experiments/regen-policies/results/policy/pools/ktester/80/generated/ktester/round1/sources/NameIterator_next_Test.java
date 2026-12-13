package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;

class NameIterator_next_Test {

    /**
     * Verify that a single call to {@code next()} moves the iterator from the
     * start of the name to the end of the first segment, making the second
     * segment the “next” one.
     */
    @Test
    void nextAdvancesToSecondSegment() {
        NameIterator it = new NameIterator("foo.bar");
        // initially positioned before the first segment
        assertEquals("foo", it.getNextSegment(), "First segment should be 'foo' before calling next()");
        // advance to the end of the first segment
        it.next();
        assertEquals("bar", it.getNextSegment(), "After next() the next segment should be 'bar'");
        // calling next() again should move past the last segment and report no more elements
        it.next();
        assertFalse(it.hasNext(), "Iterator should have no further segments after the last one");
    }

    /**
     * When the name contains only a single segment (no delimiters), {@code next()}
     * should move the position to the end of the string. Subsequent calls must
     * keep the iterator at the end and must not throw.
     */
    @Test
    void nextOnSingleSegmentStaysAtEnd() {
        NameIterator it = new NameIterator("single");
        assertTrue(it.hasNext(), "Iterator should initially have a next segment");
        assertEquals("single", it.getNextSegment(), "The only segment should be returned");
        // move to the end
        it.next();
        assertEquals(-1, it.getPreviousStart(), "Previous start should be -1 after moving to the end of a single‑segment name");
        assertFalse(it.hasNext(), "There should be no further segments after moving past the only segment");
        // calling next() again must be a no‑op and must not throw
        assertDoesNotThrow(() -> it.next(), "Calling next() when already at the end must not throw");
        assertFalse(it.hasNext(), "hasNext() must still be false after redundant next()");
    }

    /**
     * Verify that {@code next()} correctly skips over a quoted segment that
     * itself contains delimiter characters.
     */
    @Test
    void nextSkipsQuotedSegmentCorrectly() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // first segment
        assertEquals("one", it.getNextSegment(), "First segment should be 'one'");
        // move past the first delimiter
        it.next();
        // quoted segment – the iterator should treat the whole quoted text as one segment
        assertEquals("two.three", it.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
        // move past the quoted segment
        it.next();
        // final segment
        assertEquals("four", it.getNextSegment(), "After skipping quoted segment, next segment should be 'four'");
    }

    /**
     * Repeated calls to {@code next()} must advance the iterator correctly
     * through all segments of a multi‑segment name.
     */
    @Test
    void nextRepeatedCallsTraverseAllSegments() {
        NameIterator it = new NameIterator("a.b.c.d");
        String[] expected = { "a", "b", "c", "d" };
        for (String segment : expected) {
            assertEquals(segment, it.getNextSegment(), "Current segment should match expected");
            it.next();
        }
        // After the last segment the iterator should report no further elements
        assertFalse(it.hasNext(), "Iterator should have no more segments after the last one");
    }

    /**
     * Basic advancement: after calling {@code next()} on a dotted name the
     * internal position should point to the character right after the first
     * segment (i.e. the index of the first dot).
     */
    @Test
    void nextBasicAdvancement_PositionMovesCorrectly() {
        // "server.host" → first segment "server" (length 6), dot at index 6
        NameIterator it = new NameIterator("server.host");
        assertEquals("server", it.getNextSegment(), "Pre‑condition: first segment must be 'server'");
        // advance
        it.next();
        assertEquals(6, it.getPosition(), "Position should be at the dot after the first segment");
        // the next segment now must be "host"
        assertEquals("host", it.getNextSegment(), "After advancing, next segment should be 'host'");
    }

    /**
     * After moving past the only segment, {@code hasNext()} must return {@code false}.
     */
    @Test
    void nextSingleSegment_hasNextIsFalseAfterAdvance() {
        NameIterator it = new NameIterator("port");
        assertTrue(it.hasNext(), "Iterator should initially have a next segment");
        assertEquals("port", it.getNextSegment(), "Only segment should be 'port'");
        // move to the end
        it.next();
        assertFalse(it.hasNext(), "hasNext() must be false after advancing past the sole segment");
    }

    /**
     * An empty name contains no segments; invoking {@code next()} must throw
     * {@link NoSuchElementException}.
     */
    @Test
    void nextOnEmptyName_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("");
        // The iterator starts with no next segment
        assertFalse(it.hasNext(), "Empty iterator must report no next segment");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty name should raise NoSuchElementException");
    }

    /**
     * Calling {@code next()} after the last segment of a multi‑segment name must
     * raise {@link NoSuchElementException}.
     */
    @Test
    void nextAfterLastSegment_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("db.url");
        // first segment
        assertEquals("db", it.getNextSegment());
        // move to "url"
        it.next();
        assertEquals("url", it.getNextSegment());
        // now we are positioned after the last segment
        it.next();
        assertFalse(it.hasNext(), "Iterator should report no further segments");
        // second call to next() must fail
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when already past the last segment must throw NoSuchElementException");
    }

    /**
     * Constructing an iterator with a name longer than {@link NameIterator#MAX_LENGTH}
     * and then invoking {@code next()} must trigger the internal length assertion,
     * resulting in {@link IllegalArgumentException}.
     */
    @Test
    void nextWithOverlyLongName_throwsIllegalArgumentException() {
        // Build a string of length 2050 (> MAX_LENGTH which is 2048)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2050; i++) {
            sb.append('a');
        }
        NameIterator it = new NameIterator(sb.toString());
        // The exception is expected when next() tries to evaluate the name
        assertThrows(IllegalArgumentException.class, it::next, "Iterator should reject names longer than MAX_LENGTH with IllegalArgumentException");
    }

    /**
     * Passing {@code null} as the name to the constructor must cause a
     * {@link NullPointerException}. The test verifies that the exception is
     * thrown either at construction time or when {@code next()} is called.
     */
    @Test
    void nextWithNullName_throwsNullPointerException() {
        // The constructor is expected to reject null; if it does not, next() will.
        assertThrows(NullPointerException.class, () -> {
            NameIterator it = new NameIterator(null);
            // trigger any lazy validation
            it.next();
        }, "Creating a NameIterator with a null name must throw NullPointerException");
    }
}
