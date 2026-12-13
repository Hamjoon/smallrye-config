package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link NameIterator#next()}.
 *
 * The {@code NameIterator#next()} method does not return the next element directly;
 * it advances the iterator and the current element can be obtained via {@code getName()}.
 */
public class NameIterator_next_17_STest {

    @Test
    public void testNext() {
        // A typical configuration name with dot‑separated parts and an indexed segment.
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment
        assertTrue("Expected first element to be present", iterator.hasNext());
        iterator.next();                     // advance
        assertEquals("foo", iterator.getName());

        // Second segment (contains an index)
        assertTrue("Expected second element to be present", iterator.hasNext());
        iterator.next();                     // advance
        assertEquals("bar[0]", iterator.getName());

        // Third segment
        assertTrue("Expected third element to be present", iterator.hasNext());
        iterator.next();                     // advance
        assertEquals("baz", iterator.getName());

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
