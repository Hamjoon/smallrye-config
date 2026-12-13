package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple dotted name with two segments
        NameIterator it = new NameIterator("foo.bar");

        // Move to the first segment ("foo")
        assertTrue("Iterator should have a first element", it.hasNext());
        it.next();

        // Move to the second segment ("bar")
        assertTrue("Iterator should have a second element", it.hasNext());
        it.next();

        // Now the previous segment is "foo"
        assertTrue("Previous segment should equal \"foo\" after second next()",
                it.previousSegmentEquals("foo"));
        // A non‑matching string must return false
        assertFalse("Previous segment should not equal \"baz\"",
                it.previousSegmentEquals("baz"));
    }

    @Test
    public void testPreviousSegmentEqualsOnEmptyName() {
        // Edge case: empty name – there can never be a previous segment
        NameIterator emptyIt = new NameIterator("");
        // The iterator has no elements; calling previousSegmentEquals should not succeed.
        // We verify that it throws NoSuchElementException as per the current implementation.
        try {
            emptyIt.previousSegmentEquals("");
            fail("Calling previousSegmentEquals on an empty iterator should throw NoSuchElementException");
        } catch (java.util.NoSuchElementException expected) {
            // expected behaviour
        }
    }
}
