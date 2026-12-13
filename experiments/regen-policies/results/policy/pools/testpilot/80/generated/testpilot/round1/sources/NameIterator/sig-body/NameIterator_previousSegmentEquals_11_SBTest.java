package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Name with two segments separated by a dot
        NameIterator it = new NameIterator("foo.bar");

        // The previous segment (the one after the last delimiter) is "bar"
        assertTrue("Exact match of the previous segment should return true",
                it.previousSegmentEquals("bar", 0, 3));

        // A different string of the same length must not match
        assertFalse("Different segment of same length must return false",
                it.previousSegmentEquals("baz", 0, 3));

        // A longer string cannot match the previous segment
        assertFalse("Longer string cannot match the previous segment",
                it.previousSegmentEquals("bars", 0, 4));

        // A shorter string cannot match the previous segment
        assertFalse("Shorter string cannot match the previous segment",
                it.previousSegmentEquals("ba", 0, 2));

        // Verify that the method works when the iterator points to a name with a single segment
        NameIterator single = new NameIterator("single");
        assertTrue("Single‑segment name should match when the whole string is supplied",
                single.previousSegmentEquals("single", 0, 6));
        assertFalse("Mismatching single‑segment name should return false",
                single.previousSegmentEquals("sing", 0, 4));
    }
}
