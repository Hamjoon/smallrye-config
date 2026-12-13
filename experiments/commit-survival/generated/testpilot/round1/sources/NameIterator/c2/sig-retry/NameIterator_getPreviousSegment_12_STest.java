package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_STest {

    @Test
    public void testGetPreviousSegment() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Before any call to next() there is no previous segment
        assertNull("Previous segment should be null before iteration starts", iterator.getPreviousSegment());

        // First segment
        iterator.next();
        assertEquals("foo", iterator.getCurrentSegment());
        // Still no previous segment because we are at the first element
        assertNull("Previous segment should still be null after first next()", iterator.getPreviousSegment());

        // Second segment
        iterator.next();
        assertEquals("bar", iterator.getCurrentSegment());
        // Now the previous segment should be the first one
        assertEquals("foo", iterator.getPreviousSegment());

        // Third segment
        iterator.next();
        assertEquals("baz", iterator.getCurrentSegment());
        // The previous segment should now be the second one
        assertEquals("bar", iterator.getPreviousSegment());

        // No more segments left
        assertFalse("Iterator should be exhausted", iterator.hasNext());
    }
}
