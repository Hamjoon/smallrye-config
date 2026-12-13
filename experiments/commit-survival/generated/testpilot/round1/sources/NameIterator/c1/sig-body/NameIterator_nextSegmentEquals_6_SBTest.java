package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // Create an iterator over a dotted name with three segments
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // The first segment should match "alpha"
        assertTrue("First segment should equal 'alpha'", it.nextSegmentEquals("alpha"));
        // Consume the first segment
        assertEquals("alpha", it.nextSegment());

        // The second segment should match "beta"
        assertTrue("Second segment should equal 'beta'", it.nextSegmentEquals("beta"));
        // A non‑matching check must return false
        assertFalse("Second segment should not equal 'gamma'", it.nextSegmentEquals("gamma"));
        // Consume the second segment
        assertEquals("beta", it.nextSegment());

        // The third segment should match "gamma"
        assertTrue("Third segment should equal 'gamma'", it.nextSegmentEquals("gamma"));
        // Consume the third segment
        assertEquals("gamma", it.nextSegment());

        // After all segments are consumed, any comparison must be false
        assertFalse("No more segments – any comparison should be false", it.nextSegmentEquals("alpha"));
        assertFalse("No more segments – any comparison should be false", it.nextSegmentEquals(""));
    }
}
