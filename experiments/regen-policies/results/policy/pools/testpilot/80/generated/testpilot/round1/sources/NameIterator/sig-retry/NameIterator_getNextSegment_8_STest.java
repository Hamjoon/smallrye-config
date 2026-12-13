package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_STest {

    @Test
    public void testGetNextSegment() {
        // Simple dotted name
        NameIterator it = new NameIterator("foo.bar.baz");
        assertEquals("foo", it.next());
        assertEquals("bar", it.next());
        assertEquals("baz", it.next());
        // No more segments – should return null
        assertNull(it.next());

        // Name containing an indexed segment
        NameIterator itIndexed = new NameIterator("list[0].item");
        assertEquals("list[0]", itIndexed.next());
        assertEquals("item", itIndexed.next());
        assertNull(itIndexed.next());

        // Name with a single segment (no delimiter)
        NameIterator itSingle = new NameIterator("single");
        assertEquals("single", itSingle.next());
        assertNull(itSingle.next());

        // Empty name – should immediately return null
        NameIterator itEmpty = new NameIterator("");
        assertNull(itEmpty.next());
    }
}
