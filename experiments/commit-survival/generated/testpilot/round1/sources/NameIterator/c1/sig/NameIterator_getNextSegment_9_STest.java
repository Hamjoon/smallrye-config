package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_STest {

    @Test
    public void testGetNextSegment() {
        // Initialise the iterator with a dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Re‑use the same StringBuilder for each call
        StringBuilder sb = new StringBuilder();

        // First segment
        iterator.getNextSegment(sb);
        assertEquals("alpha", sb.toString());

        // Second segment – the method should overwrite the previous content
        iterator.getNextSegment(sb);
        assertEquals("beta", sb.toString());

        // Third segment
        iterator.getNextSegment(sb);
        assertEquals("gamma", sb.toString());

        // No more segments should be available
        assertFalse(iterator.hasNext());
    }
}
