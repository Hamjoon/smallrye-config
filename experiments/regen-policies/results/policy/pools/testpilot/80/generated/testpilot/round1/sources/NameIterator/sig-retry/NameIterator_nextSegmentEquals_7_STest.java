package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_STest {

    @Test
    public void testNextSegmentEquals() {
        // ----- single‑segment name -------------------------------------------------
        NameIterator single = new NameIterator("foo");

        // exact match – should succeed and move the iterator past the only segment
        assertTrue(single.nextSegmentEquals("foo", 0, 3));

        // iterator is now exhausted – any further call must return false
        assertFalse(single.nextSegmentEquals("foo", 0, 3));
        assertFalse(single.nextSegmentEquals("foobar", 0, 3));
        assertFalse(single.nextSegmentEquals("bar", 0, 3));

        // ----- multi‑segment name --------------------------------------------------
        NameIterator multi = new NameIterator("alpha.beta.gamma");

        // first segment matches a substring with a non‑zero offset
        // ("xxalpha".subSequence(2, 7) == "alpha")
        assertTrue(multi.nextSegmentEquals("xxalpha", 2, 7));

        // second segment matches directly
        assertTrue(multi.nextSegmentEquals("beta", 0, 4));

        // third segment does NOT match the supplied substring – iterator must stay on it
        assertFalse(multi.nextSegmentEquals("delta", 0, 5));

        // a second failed match must still see the same (third) segment
        assertFalse(multi.nextSegmentEquals("gamma", 0, 5));

        // finally, a correct match for the last segment
        assertTrue(multi.nextSegmentEquals("gamma", 0, 5));

        // iterator is now exhausted – any further call should return false
        assertFalse(multi.nextSegmentEquals("anything", 0, 1));
    }
}
