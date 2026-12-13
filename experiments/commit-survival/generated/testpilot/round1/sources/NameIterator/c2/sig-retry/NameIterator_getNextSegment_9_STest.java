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
        StringBuilder sb1 = new StringBuilder();
        assertNotNull("First call should return a non‑null builder", iterator.getNextSegment(sb1));
        assertEquals("my", sb1.toString());

        // 2nd segment: "prop"
        StringBuilder sb2 = new StringBuilder();
        assertNotNull("Second call should return a non‑null builder", iterator.getNextSegment(sb2));
        assertEquals("prop", sb2.toString());

        // 3rd segment: "0" (the index inside the brackets, brackets are stripped)
        StringBuilder sb3 = new StringBuilder();
        assertNotNull("Third call should return a non‑null builder", iterator.getNextSegment(sb3));
        assertEquals("0", sb3.toString());

        // 4th segment: "value"
        StringBuilder sb4 = new StringBuilder();
        assertNotNull("Fourth call should return a non‑null builder", iterator.getNextSegment(sb4));
        assertEquals("value", sb4.toString());

        // No more segments – the method should return null
        StringBuilder sb5 = new StringBuilder();
        assertNull("After the last segment the method must return null", iterator.getNextSegment(sb5));

        // -----------------------------------------------------------------
        // Additional edge‑case: an empty name should yield no segments at all.
        NameIterator emptyIter = new NameIterator("");
        StringBuilder sbEmpty = new StringBuilder();
        assertNull("Empty name must produce no segment", emptyIter.getNextSegment(sbEmpty));
    }
}
