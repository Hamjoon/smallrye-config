package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // Simple positive matches – iterator should advance on each successful match
        NameIterator it = new NameIterator("foo.bar.baz");
        assertTrue("first segment should match 'foo'", it.nextSegmentEquals("foo"));
        assertTrue("second segment should match 'bar'", it.nextSegmentEquals("bar"));
        assertTrue("third segment should match 'baz'", it.nextSegmentEquals("baz"));
        // No more segments – any further match must be false
        assertFalse("no segment left to match 'qux'", it.nextSegmentEquals("qux"));

        // Mismatch does not advance the iterator
        NameIterator it2 = new NameIterator("alpha.beta");
        assertFalse("first segment does not match 'gamma'", it2.nextSegmentEquals("gamma"));
        // After a failed match the iterator should still be on the original segment
        assertTrue("still on first segment, should match 'alpha'", it2.nextSegmentEquals("alpha"));
        // Now it should advance to the second segment
        assertTrue("second segment should match 'beta'", it2.nextSegmentEquals("beta"));
        // End of iterator – further matches are false
        assertFalse("no segment left to match 'delta'", it2.nextSegmentEquals("delta"));

        // Edge case: empty name – iterator has no segments
        NameIterator emptyIt = new NameIterator("");
        assertFalse("empty iterator should never match any segment", emptyIt.nextSegmentEquals("anything"));
    }
}
