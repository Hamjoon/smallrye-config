package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_STest {

    @Test
    public void testGetPreviousSegment() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar");

        // Before any call to next() there is no previous segment
        assertNull("Previous segment should be null before iteration", iterator.getPreviousSegment());

        // First segment
        assertTrue("Iterator should have a first segment", iterator.hasNext());
        iterator.next(); // advance to first segment
        assertEquals("First segment should be 'foo'", "foo", iterator.getPreviousSegment());

        // Second segment
        assertTrue("Iterator should have a second segment", iterator.hasNext());
        iterator.next(); // advance to second segment
        assertEquals("Second segment should be 'bar'", "bar", iterator.getPreviousSegment());

        // No more segments
        assertFalse("Iterator should be exhausted", iterator.hasNext());
        // After exhaustion the previous segment should still be the last one returned
        assertEquals("Previous segment after exhaustion should remain 'bar'", "bar", iterator.getPreviousSegment());

        // Additional sanity check with a single‑segment name
        NameIterator single = new NameIterator("single");
        assertNull("Previous segment should be null before iteration (single segment)", single.getPreviousSegment());
        assertTrue(single.hasNext());
        single.next(); // advance to the only segment
        assertEquals("Previous segment after next() (single segment) should be 'single'", "single", single.getPreviousSegment());
        assertFalse(single.hasNext());
    }
}
