package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class NameIterator_next_17_STest {

    @Test
    public void testNext() {
        // Create an iterator for a typical configuration name containing dots and an indexed segment
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                         // advance to the first segment
        assertEquals("First segment should be 'foo'", "foo", iterator.get());

        // Second segment (includes index)
        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                         // advance to the second segment
        assertEquals("Second segment should be 'bar[0]'", "bar[0]", iterator.get());

        // Third segment
        assertTrue("Iterator should have a third element", iterator.hasNext());
        iterator.next();                         // advance to the third segment
        assertEquals("Third segment should be 'baz'", "baz", iterator.get());

        // No more elements
        assertFalse("Iterator should be exhausted", iterator.hasNext());

        // Calling next() when exhausted must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected exception
        }
    }
}
