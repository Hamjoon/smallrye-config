package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SBTest {

    @Test
    public void testGetPosition() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("foo.bar");

        // Initially the position should be at the start of the string (0)
        assertEquals("Initial position should be 0", 0, iterator.getPosition());

        // The iterator must have a next element and the first segment should be "foo"
        assertTrue("Iterator should have a first segment", iterator.hasNext());
        iterator.next();                         // advance to the first segment
        String first = iterator.getCurrent();    // retrieve the segment value
        assertEquals("First segment", "foo", first);

        // After reading the first segment the position should be just after the dot
        // "foo.bar" -> indices: f0 o1 o2 .3 b4 a5 r6
        // Position after first segment (and skipping the dot) is 4
        assertEquals("Position after first segment", 4, iterator.getPosition());

        // The iterator must still have a next element and the second segment should be "bar"
        assertTrue("Iterator should have a second segment", iterator.hasNext());
        iterator.next();                         // advance to the second segment
        String second = iterator.getCurrent();   // retrieve the segment value
        assertEquals("Second segment", "bar", second);

        // After reading the last segment the position should be at the end of the string (length 7)
        assertEquals("Position after last segment", 7, iterator.getPosition());

        // No more elements should be available
        assertFalse("Iterator should be exhausted", iterator.hasNext());
    }
}
