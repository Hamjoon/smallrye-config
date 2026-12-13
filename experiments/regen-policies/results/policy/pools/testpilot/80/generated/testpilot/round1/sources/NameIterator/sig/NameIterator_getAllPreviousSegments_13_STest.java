package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_STest {

    @Test
    public void testGetAllPreviousSegments() {
        // Create an iterator for a dotted name with three segments
        NameIterator it = new NameIterator("a.b.c");

        // Before any call to next() no segment has been visited
        assertEquals("", it.getAllPreviousSegments());

        // First segment
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("a", it.getAllPreviousSegments());

        // Second segment
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertEquals("a.b", it.getAllPreviousSegments());

        // Third (last) segment
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertEquals("a.b.c", it.getAllPreviousSegments());

        // No more segments left
        assertFalse(it.hasNext());

        // After iteration the full name should still be returned
        assertEquals("a.b.c", it.getAllPreviousSegments());

        // Additional sanity check with a single‑segment name
        NameIterator single = new NameIterator("single");
        assertEquals("", single.getAllPreviousSegments());
        assertTrue(single.hasNext());
        assertEquals("single", single.next());
        assertEquals("single", single.getAllPreviousSegments());
        assertFalse(single.hasNext());
    }
}
