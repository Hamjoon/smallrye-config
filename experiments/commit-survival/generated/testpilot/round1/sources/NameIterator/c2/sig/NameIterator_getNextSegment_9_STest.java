package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_STest {

    @Test
    public void testGetNextSegment() {
        // A typical configuration name containing dot‑separated parts and an indexed part.
        NameIterator iterator = new NameIterator("my.prop[0].value");

        // 1st segment: "my"
        StringBuilder sb = new StringBuilder();
        assertNotNull("First call should return a non‑null builder", iterator.getNextSegment(sb));
        assertEquals("my", sb.toString());

        // 2nd segment: "prop"
        sb.setLength(0);
        assertNotNull("Second call should return a non‑null builder", iterator.getNextSegment(sb));
        assertEquals("prop", sb.toString());

        // 3rd segment: "0" (the index inside the brackets, brackets are stripped)
        sb.setLength(0);
        assertNotNull("Third call should return a non‑null builder", iterator.getNextSegment(sb));
        assertEquals("0", sb.toString());

        // 4th segment: "value"
        sb.setLength(0);
        assertNotNull("Fourth call should return a non‑null builder", iterator.getNextSegment(sb));
        assertEquals("value", sb.toString());

        // No more segments – the method should return null
        sb.setLength(0);
        assertNull("After the last segment the method must return null", iterator.getNextSegment(sb));

        // -----------------------------------------------------------------
        // Additional edge‑case: an empty name should yield no segments at all.
        NameIterator emptyIter = new NameIterator("");
        sb.setLength(0);
        assertNull("Empty name must produce no segment", emptyIter.getNextSegment(sb));
    }
}
