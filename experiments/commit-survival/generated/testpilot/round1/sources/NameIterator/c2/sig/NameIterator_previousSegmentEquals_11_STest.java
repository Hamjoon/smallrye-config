package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create an iterator over a dotted name
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // No segment has been visited yet – previousSegmentEquals must be false
        assertFalse("No previous segment should be present at the start",
                it.previousSegmentEquals("alpha", 0, 5));

        // Visit the first segment
        assertEquals("alpha", it.next());

        // Now the previous segment is "alpha"
        assertTrue("The previous segment should match \"alpha\"",
                it.previousSegmentEquals("alpha", 0, 5));

        // Visit the second segment
        assertEquals("beta", it.next());

        // The previous segment is now "beta"
        assertTrue("The previous segment should match \"beta\"",
                it.previousSegmentEquals("beta", 0, 4));

        // Verify that an offset/length slice works correctly
        String other = "xxbetaYY";
        // Slice "beta" starts at offset 2 with length 4
        assertTrue("Slice of other string should match previous segment \"beta\"",
                it.previousSegmentEquals(other, 2, 4));

        // A non‑matching string must return false
        assertFalse("Previous segment does not equal \"gamma\"",
                it.previousSegmentEquals("gamma", 0, 5));
    }
}
