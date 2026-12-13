package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_STest {

    @Test
    public void testNextSegmentEquals() {
        // Simple positive matches – each call should consume the matched segment
        NameIterator it = NameIterator.of("foo.bar.baz");
        assertTrue("first segment should match 'foo'", it.nextSegmentEquals("foo"));
        assertTrue("second segment should match 'bar'", it.nextSegmentEquals("bar"));
        assertTrue("third segment should match 'baz'", it.nextSegmentEquals("baz"));
        // No more segments left – any further call must return false
        assertFalse("no segment left, should return false", it.nextSegmentEquals("anything"));

        // A non‑matching call must not advance the iterator
        NameIterator it2 = NameIterator.of("alpha.beta");
        assertFalse("first segment does not match 'gamma'", it2.nextSegmentEquals("gamma"));
        // The iterator should still be positioned at the first segment
        assertTrue("still at first segment, should match 'alpha'", it2.nextSegmentEquals("alpha"));
        assertTrue("now at second segment, should match 'beta'", it2.nextSegmentEquals("beta"));
        assertFalse("no more segments, should return false", it2.nextSegmentEquals("delta"));

        // Single‑segment name
        NameIterator it3 = NameIterator.of("single");
        assertTrue("single segment should match 'single'", it3.nextSegmentEquals("single"));
        assertFalse("iterator exhausted, should return false", it3.nextSegmentEquals("anything"));
    }
}
