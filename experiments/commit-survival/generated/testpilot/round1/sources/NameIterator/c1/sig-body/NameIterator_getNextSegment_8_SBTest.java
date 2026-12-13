package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // A typical configuration name containing dot‑separated segments and an indexed segment
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment
        String seg1 = iterator.getNextSegment();
        assertEquals("First segment should be 'foo'", "foo", seg1);

        // Second segment – the index is part of the segment
        String seg2 = iterator.getNextSegment();
        assertEquals("Second segment should be 'bar[0]'", "bar[0]", seg2);

        // Third segment
        String seg3 = iterator.getNextSegment();
        assertEquals("Third segment should be 'baz'", "baz", seg3);

        // No more segments – should return null
        String seg4 = iterator.getNextSegment();
        assertNull("After the last segment getNextSegment() must return null", seg4);
    }
}
