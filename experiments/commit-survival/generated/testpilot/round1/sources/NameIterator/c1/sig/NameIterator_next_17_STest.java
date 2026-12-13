package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link NameIterator#next()}.
 */
public class NameIterator_next_17_STest {

    @Test
    public void testNext() {
        // A typical configuration name with dot‑separated parts and an indexed segment.
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment
        assertTrue("Expected first element to be present", iterator.hasNext());
        assertEquals("foo", iterator.next());

        // Second segment (contains an index)
        assertTrue("Expected second element to be present", iterator.hasNext());
        assertEquals("bar[0]", iterator.next());

        // Third segment
        assertTrue("Expected third element to be present", iterator.hasNext());
        assertEquals("baz", iterator.next());

        // No more elements
        assertFalse("Expected no further elements", iterator.hasNext());

        // Calling next() when no elements remain should throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after iteration should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
