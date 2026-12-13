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

        // After first segment ("a") the iterator has moved past the first segment,
        // therefore the previous part now contains that segment.
        assertTrue(it.hasNext());
        it.next();
        assertEquals("a", it.getAllPreviousSegments());

        // After second segment ("b") the previous part contains the first two
        // segments separated by a dot.
        assertTrue(it.hasNext());
        it.next();
        assertEquals("a.b", it.getAllPreviousSegments());

        // After third segment ("c") the previous part contains the whole original
        // string (there are no more segments left).
        assertTrue(it.hasNext());
        it.next();
        assertEquals("a.b.c", it.getAllPreviousSegments());

        // No more segments – the previous part stays the same
        assertFalse(it.hasNext());
        assertEquals("a.b.c", it.getAllPreviousSegments());

        // Edge case: empty name – position is -1, result must be empty
        NameIterator emptyIt = new NameIterator("");
        assertEquals("", emptyIt.getAllPreviousSegments());
    }
}
