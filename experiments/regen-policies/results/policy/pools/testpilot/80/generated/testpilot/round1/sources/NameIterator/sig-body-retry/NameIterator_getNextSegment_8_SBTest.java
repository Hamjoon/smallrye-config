package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // Simple dot‑separated name
        NameIterator simple = new NameIterator("foo.bar.baz");
        assertEquals("foo", simple.next());
        assertEquals("bar", simple.next());
        assertEquals("baz", simple.next());
        assertFalse(simple.hasNext());

        // Name containing an indexed segment
        NameIterator indexed = new NameIterator("my.prop[0].value");
        assertEquals("my", indexed.next());
        assertEquals("prop[0]", indexed.next());
        assertEquals("value", indexed.next());
        assertFalse(indexed.hasNext());

        // Empty name should yield no segments
        NameIterator empty = new NameIterator("");
        assertFalse(empty.hasNext());

        // Single segment without delimiters
        NameIterator single = new NameIterator("single");
        assertEquals("single", single.next());
        assertFalse(single.hasNext());
    }
}
