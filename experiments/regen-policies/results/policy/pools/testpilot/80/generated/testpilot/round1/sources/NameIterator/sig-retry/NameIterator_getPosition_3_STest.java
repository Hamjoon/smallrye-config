package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_STest {

    @Test
    public void testGetPosition() {
        // The name we will iterate over
        String name = "foo.bar.baz";
        NameIterator it = new NameIterator(name);

        // Before any call to next() the iterator should be at the start of the string
        assertEquals("Initial position should be 0", 0, it.getPosition());

        // First segment
        assertTrue("Iterator should have a first element", it.hasNext());
        it.next();                                   // advance to the first segment
        assertEquals("First segment should be 'foo'", "foo", it.getSegment());
        // Position should now be just after the first delimiter (the dot after "foo")
        assertEquals("Position after first segment should be 4 (index after 'foo.')", 4, it.getPosition());

        // Second segment
        assertTrue("Iterator should have a second element", it.hasNext());
        it.next();                                   // advance to the second segment
        assertEquals("Second segment should be 'bar'", "bar", it.getSegment());
        // Position should now be just after the second delimiter (the dot after "bar")
        assertEquals("Position after second segment should be 8 (index after 'foo.bar.')", 8, it.getPosition());

        // Third segment
        assertTrue("Iterator should have a third element", it.hasNext());
        it.next();                                   // advance to the third segment
        assertEquals("Third segment should be 'baz'", "baz", it.getSegment());
        // Position should now be at the end of the original string
        assertEquals("Position after last segment should be the length of the name (11)", name.length(), it.getPosition());

        // No more elements should be left
        assertFalse("Iterator should be exhausted", it.hasNext());
    }
}
