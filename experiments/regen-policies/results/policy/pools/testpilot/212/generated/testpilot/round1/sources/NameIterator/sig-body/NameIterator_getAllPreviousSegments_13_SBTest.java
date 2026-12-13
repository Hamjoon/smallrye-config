package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_SBTest {

    @Test
    public void testGetAllPreviousSegments() {
        // Simple dotted name
        NameIterator it = new NameIterator("a.b.c");

        // Before any iteration the position is -1 → empty string
        assertEquals("", it.getAllPreviousSegments());

        // After first segment the position points to the start of "a" (index 0) → still empty
        assertTrue(it.hasNext());
        it.next(); // moves to "a"
        assertEquals("", it.getAllPreviousSegments());

        // After second segment the position points to the start of "b" (index 2) → "a."
        assertTrue(it.hasNext());
        it.next(); // moves to "b"
        assertEquals("a.", it.getAllPreviousSegments());

        // After third segment the position points to the start of "c" (index 4) → "a.b."
        assertTrue(it.hasNext());
        it.next(); // moves to "c"
        assertEquals("a.b.", it.getAllPreviousSegments());

        // No more segments – getAllPreviousSegments should still return the full prefix
        assertFalse(it.hasNext());
        assertEquals("a.b.", it.getAllPreviousSegments());

        // Edge case: empty name
        NameIterator emptyIt = new NameIterator("");
        assertEquals("", emptyIt.getAllPreviousSegments());
        assertFalse(emptyIt.hasNext());
    }
}
