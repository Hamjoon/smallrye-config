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
        assertEquals("first segment should be 'foo'", "foo", it.next());
        // second segment is "bar"
        assertEquals("second segment should be 'bar'", "bar", it.next());
        // third segment is "baz"
        assertEquals("third segment should be 'baz'", "baz", it.next());
        // no more segments – any further call must return false
        assertFalse("no more segments – should be false", it.hasNext());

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
        assertEquals("single segment should match itself", "single", it3.next());
        assertFalse("no more segments – should be false", it3.hasNext());

        // -------------------------------------------------
        // 4. Empty name – should never match any non‑empty string
        // -------------------------------------------------
        NameIterator it4 = new NameIterator("");
        assertFalse("empty name should not match 'anything'", it4.nextSegmentEquals("anything"));
        assertFalse("empty iterator should have no next segment", it4.hasNext());
    }
}
