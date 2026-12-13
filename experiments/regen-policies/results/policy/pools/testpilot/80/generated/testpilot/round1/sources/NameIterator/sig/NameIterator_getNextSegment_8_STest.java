package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_STest {

    @Test
    public void testGetNextSegment() {
        // Simple dotted name
        NameIterator it = new NameIterator("foo.bar.baz");
        assertEquals("foo", it.getNextSegment());
        assertEquals("bar", it.getNextSegment());
        assertEquals("baz", it.getNextSegment());
        // No more segments – should return null
        assertNull(it.getNextSegment());

        // Name containing an indexed segment
        NameIterator itIndexed = new NameIterator("list[0].item");
        assertEquals("list[0]", itIndexed.getNextSegment());
        assertEquals("item", itIndexed.getNextSegment());
        assertNull(itIndexed.getNextSegment());

        // Name with a single segment (no delimiter)
        NameIterator itSingle = new NameIterator("single");
        assertEquals("single", itSingle.getNextSegment());
        assertNull(itSingle.getNextSegment());

        // Empty name – should immediately return null
        NameIterator itEmpty = new NameIterator("");
        assertNull(itEmpty.getNextSegment());
    }
}
