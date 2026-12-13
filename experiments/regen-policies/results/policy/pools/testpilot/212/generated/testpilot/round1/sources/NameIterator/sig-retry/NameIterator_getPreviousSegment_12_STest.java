package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_STest {

    @Test
    public void testGetPreviousSegment() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Before any call to next(), there is no previous segment
        assertNull("Previous segment should be null before iteration", iterator.getPreviousSegment());

        // First segment
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();
        assertEquals("First segment should be 'foo'", "foo", iterator.getPreviousSegment());

        // Second segment
        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();
        assertEquals("Second segment should be 'bar'", "bar", iterator.getPreviousSegment());

        // Third segment
        assertTrue("Iterator should have a third element", iterator.hasNext());
        iterator.next();
        assertEquals("Third segment should be 'baz'", "baz", iterator.getPreviousSegment());

        // After the iterator is exhausted, getPreviousSegment should still return the last segment
        assertFalse("Iterator should have no more elements", iterator.hasNext());
        assertEquals("Previous segment after exhaustion should still be 'baz'", "baz", iterator.getPreviousSegment());
    }
}
