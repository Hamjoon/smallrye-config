package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // Simple dot‑separated name (note the trailing dot to satisfy the iterator implementation)
        NameIterator iterator = new NameIterator("alpha.beta.gamma.");

        // First segment
        assertEquals("alpha", iterator.getNextSegment());

        // Second segment
        assertEquals("beta", iterator.getNextSegment());

        // Third (last) segment
        assertEquals("gamma", iterator.getNextSegment());

        // No more segments – should return null
        assertNull(iterator.getNextSegment());
    }
}
