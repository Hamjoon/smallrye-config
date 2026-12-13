package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_STest {

    @Test
    public void testGetAllPreviousSegments() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Before any iteration, no previous segments should be recorded
        assertEquals("", iterator.getAllPreviousSegments());

        // First segment
        assertTrue(iterator.hasNext());
        iterator.next();                                   // advance to first segment
        assertEquals("alpha", iterator.getCurrentSegment()); // verify the segment
        assertEquals("alpha", iterator.getAllPreviousSegments());

        // Second segment
        assertTrue(iterator.hasNext());
        iterator.next();                                   // advance to second segment
        assertEquals("beta", iterator.getCurrentSegment()); // verify the segment
        assertEquals("alpha.beta", iterator.getAllPreviousSegments());

        // Third (last) segment
        assertTrue(iterator.hasNext());
        iterator.next();                                   // advance to third segment
        assertEquals("gamma", iterator.getCurrentSegment()); // verify the segment
        assertEquals("alpha.beta.gamma", iterator.getAllPreviousSegments());

        // No more segments left
        assertFalse(iterator.hasNext());
        // The previous‑segments string should remain unchanged after the iterator is exhausted
        assertEquals("alpha.beta.gamma", iterator.getAllPreviousSegments());

        // Edge case: an iterator created with an empty name
        NameIterator emptyIterator = new NameIterator("");
        assertEquals("", emptyIterator.getAllPreviousSegments());
        assertFalse(emptyIterator.hasNext());
    }
}
