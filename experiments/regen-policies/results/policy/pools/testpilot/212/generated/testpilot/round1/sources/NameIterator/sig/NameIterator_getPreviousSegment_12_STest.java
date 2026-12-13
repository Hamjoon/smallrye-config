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
        String first = iterator.next();
        assertEquals("First segment should be 'foo'", "foo", first);
        assertEquals("Previous segment after first next() should be 'foo'", "foo", iterator.getPreviousSegment());

        // Second segment
        String second = iterator.next();
        assertEquals("Second segment should be 'bar'", "bar", second);
        assertEquals("Previous segment after second next() should be 'bar'", "bar", iterator.getPreviousSegment());

        // Third segment
        String third = iterator.next();
        assertEquals("Third segment should be 'baz'", "baz", third);
        assertEquals("Previous segment after third next() should be 'baz'", "baz", iterator.getPreviousSegment());

        // After the iterator is exhausted, getPreviousSegment should still return the last segment
        assertFalse("Iterator should have no more elements", iterator.hasNext());
        assertEquals("Previous segment after exhaustion should still be 'baz'", "baz", iterator.getPreviousSegment());
    }
}
