package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_STest {

    @Test
    public void testNextSegmentEquals() {
        // iterator over a single‑segment name
        NameIterator single = new NameIterator("foo");
        // exact match
        assertTrue(single.nextSegmentEquals("foo", 0, 3));
        // mismatch – different content
        assertFalse(single.nextSegmentEquals("bar", 0, 3));
        // mismatch – same prefix but different length
        assertFalse(single.nextSegmentEquals("foobar", 0, 3));

        // iterator over a multi‑segment name
        NameIterator multi = new NameIterator("alpha.beta.gamma");
        // first segment matches a substring with non‑zero offset
        assertTrue(multi.nextSegmentEquals("xxalpha", 2, 5));
        // second segment matches directly
        assertTrue(multi.nextSegmentEquals("beta", 0, 4));
        // third segment does NOT match the supplied substring
        assertFalse(multi.nextSegmentEquals("delta", 0, 5));
        // after the last successful match the iterator is positioned at the third segment;
        // a false match must not advance it, so another call still sees the same segment
        assertFalse(multi.nextSegmentEquals("gamma", 0, 5));
        // finally, a correct match for the last segment
        assertTrue(multi.nextSegmentEquals("gamma", 0, 5));
        // iterator is now exhausted – any further call should return false
        assertFalse(multi.nextSegmentEquals("anything", 0, 1));
    }
}
