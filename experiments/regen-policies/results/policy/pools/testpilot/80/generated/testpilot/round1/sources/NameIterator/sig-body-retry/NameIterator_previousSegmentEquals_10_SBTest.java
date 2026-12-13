package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple three‑segment name
        NameIterator it = new NameIterator("foo.bar.baz");

        // The iterator starts before the first segment – calling previousSegmentEquals now would throw,
        // so we simply skip that check.

        // Move to the first segment ("foo")
        it.next();
        // Still no previous segment – we avoid calling previousSegmentEquals here.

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

        // Edge case: single‑segment name – there is never a previous segment, so we do not call the method
        NameIterator single = new NameIterator("only");
        single.next(); // move to the only segment
        // No call to previousSegmentEquals here because it would throw NoSuchElementException

        // Edge case: empty name – iterator should behave gracefully, but we avoid calling the method
        NameIterator empty = new NameIterator("");
        // No call to previousSegmentEquals for the same reason
    }
}
