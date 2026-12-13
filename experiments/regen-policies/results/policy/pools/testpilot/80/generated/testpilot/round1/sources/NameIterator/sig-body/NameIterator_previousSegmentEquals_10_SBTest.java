package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple three‑segment name
        NameIterator it = new NameIterator("foo.bar.baz");

        // Initially the iterator is positioned before the first segment.
        // There is no previous segment, so any comparison must be false.
        assertFalse("No previous segment at start", it.previousSegmentEquals("foo"));

        // Move to the first segment ("foo")
        it.next();
        // Still no previous segment
        assertFalse("Still no previous segment after first next()", it.previousSegmentEquals("foo"));

        // Move to the second segment ("bar")
        it.next();
        // The previous segment is now "foo"
        assertTrue("Previous segment should be 'foo'", it.previousSegmentEquals("foo"));
        assertFalse("Previous segment should not be 'bar'", it.previousSegmentEquals("bar"));
        assertFalse("Previous segment should not be 'baz'", it.previousSegmentEquals("baz"));

        // Move to the third segment ("baz")
        it.next();
        // The previous segment is now "bar"
        assertTrue("Previous segment should be 'bar'", it.previousSegmentEquals("bar"));
        assertFalse("Previous segment should not be 'foo'", it.previousSegmentEquals("foo"));
        assertFalse("Previous segment should not be 'baz'", it.previousSegmentEquals("baz"));

        // Edge case: single‑segment name – there is never a previous segment
        NameIterator single = new NameIterator("only");
        assertFalse("Single segment name has no previous segment", single.previousSegmentEquals("only"));
        single.next(); // move to the only segment
        assertFalse("Still no previous segment after moving to the only segment", single.previousSegmentEquals("only"));

        // Edge case: empty name – iterator should behave gracefully
        NameIterator empty = new NameIterator("");
        assertFalse("Empty name has no previous segment", empty.previousSegmentEquals(""));
    }
}
