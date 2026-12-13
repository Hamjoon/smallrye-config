package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // Simple dot‑delimited name
        NameIterator dotIter = new NameIterator("foo.bar");

        // Exact match of the first segment
        assertTrue(dotIter.nextSegmentEquals("foo", 0, 3));

        // Length longer than the segment – should be false
        assertFalse(dotIter.nextSegmentEquals("foobar", 0, 6));

        // Using an offset in the other string – still matches the first segment
        assertTrue(dotIter.nextSegmentEquals("xxfoo", 2, 3));

        // Length shorter than the segment – should be false
        assertFalse(dotIter.nextSegmentEquals("fo", 0, 2));

        // Length equal but characters differ – should be false
        assertFalse(dotIter.nextSegmentEquals("fob", 0, 3));

        // Hyphen is also a segment delimiter in SmallRye Config
        NameIterator hyphenIter = new NameIterator("alpha-beta.gamma");

        // First segment matches
        assertTrue(hyphenIter.nextSegmentEquals("alpha", 0, 5));

        // First segment does not match because of length mismatch
        assertFalse(hyphenIter.nextSegmentEquals("alpha", 0, 4));

        // First segment does not match because of character mismatch
        assertFalse(hyphenIter.nextSegmentEquals("alphi", 0, 5));

        // Verify that a longer expected length than the actual segment returns false
        assertFalse(hyphenIter.nextSegmentEquals("alpha-beta", 0, 10));
    }
}
