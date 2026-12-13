package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // -------------------------------------------------
        // 1. Positive matches – iterator should advance
        // -------------------------------------------------
        NameIterator it = new NameIterator("foo.bar.baz");

        // first segment is "foo"
        assertTrue("first segment should match 'foo'", it.nextSegmentEquals("foo"));
        // after a successful match the iterator must now point to the next segment ("bar")
        assertTrue("second segment should match 'bar'", it.nextSegmentEquals("bar"));
        // third segment is "baz"
        assertTrue("third segment should match 'baz'", it.nextSegmentEquals("baz"));
        // no more segments – any further call must return false
        assertFalse("no more segments – should be false", it.nextSegmentEquals("anything"));

        // -------------------------------------------------
        // 2. Negative match – iterator must NOT advance
        // -------------------------------------------------
        NameIterator it2 = new NameIterator("alpha.beta");

        // first segment is "alpha", we ask for a non‑matching value
        assertFalse("non‑matching segment should return false", it2.nextSegmentEquals("gamma"));
        // iterator must still be at the first segment, so a correct match now succeeds
        assertTrue("after a failed match the iterator should still be at 'alpha'", it2.nextSegmentEquals("alpha"));
        // now the iterator has moved to the second segment
        assertTrue("second segment should match 'beta'", it2.nextSegmentEquals("beta"));
        // and we are at the end again
        assertFalse("end of iterator – should be false", it2.nextSegmentEquals("beta"));

        // -------------------------------------------------
        // 3. Single‑segment name
        // -------------------------------------------------
        NameIterator it3 = new NameIterator("single");
        assertTrue("single segment should match itself", it3.nextSegmentEquals("single"));
        assertFalse("no more segments – should be false", it3.nextSegmentEquals("single"));

        // -------------------------------------------------
        // 4. Empty name – should never match any non‑empty string
        // -------------------------------------------------
        NameIterator it4 = new NameIterator("");
        assertFalse("empty name should not match 'anything'", it4.nextSegmentEquals("anything"));
    }
}
