package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_SBTest {

    @Test
    public void testGetAllPreviousSegments() {
        // Normal name with three segments
        NameIterator it = new NameIterator("a.b.c");

        // Before any iteration the position is -1 → empty string
        assertEquals("", it.getAllPreviousSegments());

        // After first segment ("a") the position points to the start of "a"
        // → still no previous characters
        assertTrue(it.hasNext());
        it.next();
        assertEquals("", it.getAllPreviousSegments());

        // After second segment ("b") the position points to the start of "b"
        // → previous characters include the first segment and the dot
        assertTrue(it.hasNext());
        it.next();
        assertEquals("a.", it.getAllPreviousSegments());

        // After third segment ("c") the position points to the start of "c"
        // → previous characters include the first two segments and their dots
        assertTrue(it.hasNext());
        it.next();
        assertEquals("a.b.", it.getAllPreviousSegments());

        // No more segments – the previous part stays the same
        assertFalse(it.hasNext());
        assertEquals("a.b.", it.getAllPreviousSegments());

        // Edge case: empty name – position is -1, result must be empty
        NameIterator emptyIt = new NameIterator("");
        assertEquals("", emptyIt.getAllPreviousSegments());
    }
}
