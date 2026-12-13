package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_STest {

    @Test
    public void testGetNextSegment() {
        // Initialise the iterator with a dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Re‑use the same StringBuilder for each call, but clear it before each use
        StringBuilder sb = new StringBuilder();

        // First segment
        iterator.getNextSegment(sb);
        assertEquals("alpha", sb.toString());

        // Second segment – clear the builder so the method can write the next segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("beta", sb.toString());

        // Third segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("gamma", sb.toString());

        // No more segments should be available
        assertFalse(iterator.hasNext());
    }
}
