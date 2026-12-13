package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_STest {

    @Test
    public void testGetAllPreviousSegments() {
        // Test with a multi‑segment name
        NameIterator multi = new NameIterator("foo.bar.baz");

        // Before any iteration there are no previous segments
        assertEquals("", multi.getAllPreviousSegments());

        // After first segment
        assertTrue(multi.hasNext());
        assertEquals("foo", multi.next());
        assertEquals("foo", multi.getAllPreviousSegments());

        // After second segment
        assertTrue(multi.hasNext());
        assertEquals("bar", multi.next());
        assertEquals("foo.bar", multi.getAllPreviousSegments());

        // After third (last) segment
        assertTrue(multi.hasNext());
        assertEquals("baz", multi.next());
        assertEquals("foo.bar.baz", multi.getAllPreviousSegments());

        // No more segments – getAllPreviousSegments should stay the same
        assertFalse(multi.hasNext());
        assertEquals("foo.bar.baz", multi.getAllPreviousSegments());

        // Test with a single‑segment name
        NameIterator single = new NameIterator("single");
        assertEquals("", single.getAllPreviousSegments());

        assertTrue(single.hasNext());
        assertEquals("single", single.next());
        assertEquals("single", single.getAllPreviousSegments());

        assertFalse(single.hasNext());
        assertEquals("single", single.getAllPreviousSegments());
    }
}
