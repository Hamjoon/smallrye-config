package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // A typical configuration name containing dot‑separated segments and an indexed segment
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment
        assertTrue("There should be a first segment", iterator.hasNext());
        String seg1 = iterator.next();
        assertEquals("First segment should be 'foo'", "foo", seg1);

        // Second segment – the index is part of the segment
        assertTrue("There should be a second segment", iterator.hasNext());
        String seg2 = iterator.next();
        assertEquals("Second segment should be 'bar[0]'", "bar[0]", seg2);

        // Third segment
        assertTrue("There should be a third segment", iterator.hasNext());
        String seg3 = iterator.next();
        assertEquals("Third segment should be 'baz'", "baz", seg3);

        // No more segments – iterator must be exhausted
        assertFalse("After the last segment the iterator must be exhausted", iterator.hasNext());
    }
}
