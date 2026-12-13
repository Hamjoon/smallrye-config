package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // Simple positive matches – iterator should advance on each successful match.
        // The NameIterator does not automatically move to the next segment after a successful
        // nextSegmentEquals() call, so we advance manually with nextSegment().
        NameIterator it = new NameIterator("foo.bar.baz");

        // first segment
        assertTrue("first segment should match 'foo'", it.nextSegmentEquals("foo"));
        // move to the next segment
        it.nextSegment();

        // second segment
        assertTrue("second segment should match 'bar'", it.nextSegmentEquals("bar"));
        // move to the next segment
        it.nextSegment();

        // third segment
        assertTrue("third segment should match 'baz'", it.nextSegmentEquals("baz"));
        // move past the last segment
        it.nextSegment();

        // No more segments – any further match must be false
        assertFalse("no segment left to match 'qux'", it.nextSegmentEquals("qux"));

        // Mismatch does not advance the iterator
        NameIterator it2 = new NameIterator("alpha.beta");
        assertFalse("first segment does not match 'gamma'", it2.nextSegmentEquals("gamma"));
        // iterator is still on the first segment, so a correct match should succeed
        assertTrue("still on first segment, should match 'alpha'", it2.nextSegmentEquals("alpha"));
        // advance to the second segment
        it2.nextSegment();
        // second segment should match 'beta'
        assertTrue("second segment should match 'beta'", it2.nextSegmentEquals("beta"));
        // move past the last segment
        it2.nextSegment();
        // End of iterator – further matches are false
        assertFalse("no segment left to match 'delta'", it2.nextSegmentEquals("delta"));

        // Edge case: empty name – iterator has no segments
        NameIterator emptyIt = new NameIterator("");
        assertFalse("empty iterator should never match any segment", emptyIt.nextSegmentEquals("anything"));
    }
}
