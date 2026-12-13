package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // At the very start there is no previous segment
        assertFalse("No previous segment should be present initially",
                iterator.previousSegmentEquals("alpha"));

        // Move to the first segment ("alpha")
        assertEquals("alpha", iterator.nextSegment());
        // Still no previous segment after the first call to nextSegment()
        assertFalse("Previous segment should still be absent after first segment",
                iterator.previousSegmentEquals("alpha"));

        // Move to the second segment ("beta")
        assertEquals("beta", iterator.nextSegment());
        // Now the previous segment is "alpha"
        assertTrue("Previous segment should be 'alpha' before 'beta'",
                iterator.previousSegmentEquals("alpha"));
        // It should not match the current segment
        assertFalse("Previous segment should not be 'beta' before 'beta'",
                iterator.previousSegmentEquals("beta"));

        // Move to the third segment ("gamma")
        assertEquals("gamma", iterator.nextSegment());
        // The previous segment is now "beta"
        assertTrue("Previous segment should be 'beta' before 'gamma'",
                iterator.previousSegmentEquals("beta"));
        // It should no longer be "alpha"
        assertFalse("Previous segment should not be 'alpha' before 'gamma'",
                iterator.previousSegmentEquals("alpha"));
    }
}
