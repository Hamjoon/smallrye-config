package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_STest {

    @Test
    public void testNextSegmentEquals() {
        // Create an iterator over a dot‑separated name
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // The first segment is "alpha"
        assertTrue(it.nextSegmentEquals("alpha", 0, 5));
        // Different content – should be false
        assertFalse(it.nextSegmentEquals("alphb", 0, 5));

        // Use an offset/length that points to the same characters inside a larger string
        String other = "xxalphaYY";
        assertTrue(it.nextSegmentEquals(other, 2, 5));

        // Advance to the next segment ("beta") and test again
        it.nextSegment(); // moves iterator to "beta"
        assertTrue(it.nextSegmentEquals("beta", 0, 4));
        // Mismatch on the same segment
        assertFalse(it.nextSegmentEquals("bet", 0, 3));

        // Advance to the last segment ("gamma") and verify a true match with offset/len
        it.nextSegment(); // moves iterator to "gamma"
        String longer = "12345gamma678";
        assertTrue(it.nextSegmentEquals(longer, 5, 5));
        // Verify a false match on the last segment
        assertFalse(it.nextSegmentEquals("gamm", 0, 4));
    }
}
