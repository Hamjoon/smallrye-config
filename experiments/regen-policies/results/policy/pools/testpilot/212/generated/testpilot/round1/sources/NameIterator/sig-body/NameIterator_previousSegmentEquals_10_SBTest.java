package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple dotted name with two segments
        NameIterator it = new NameIterator("foo.bar");

        // At the very beginning there is no previous segment
        assertFalse("No previous segment should be present before any iteration",
                it.previousSegmentEquals("foo"));

        // Move to the first segment ("foo")
        if (it.hasNext()) {
            it.next();
        }
        // Still no previous segment because we are at the first element
        assertFalse("Previous segment should still be absent after first next()",
                it.previousSegmentEquals("foo"));

        // Move to the second segment ("bar")
        if (it.hasNext()) {
            it.next();
        }
        // Now the previous segment is "foo"
        assertTrue("Previous segment should equal \"foo\" after second next()",
                it.previousSegmentEquals("foo"));
        // A non‑matching string must return false
        assertFalse("Previous segment should not equal \"baz\"",
                it.previousSegmentEquals("baz"));

        // Edge case: empty name – there can never be a previous segment
        NameIterator emptyIt = new NameIterator("");
        assertFalse("Empty iterator must never have a previous segment",
                emptyIt.previousSegmentEquals(""));
    }
}
