package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_STest {

    @Test
    public void testGetAllPreviousSegments() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Before any call to next() the previous segments should be empty
        assertEquals("", iterator.getAllPreviousSegments());

        // After first segment
        assertTrue(iterator.hasNext());
        iterator.next(); // moves to "foo"
        assertEquals("foo", iterator.getAllPreviousSegments());

        // After second segment
        assertTrue(iterator.hasNext());
        iterator.next(); // moves to "bar"
        assertEquals("foo.bar", iterator.getAllPreviousSegments());

        // After third (last) segment
        assertTrue(iterator.hasNext());
        iterator.next(); // moves to "baz"
        assertEquals("foo.bar.baz", iterator.getAllPreviousSegments());

        // No more segments left
        assertFalse(iterator.hasNext());
        // The full name should still be returned
        assertEquals("foo.bar.baz", iterator.getAllPreviousSegments());
    }
}
