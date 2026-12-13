package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // Simple dot‑separated name
        NameIterator simple = new NameIterator("foo.bar.baz");
        assertEquals("foo", simple.getNextSegment());
        assertEquals("bar", simple.getNextSegment());
        assertEquals("baz", simple.getNextSegment());
        assertNull(simple.getNextSegment());

        // Name containing an indexed segment
        NameIterator indexed = new NameIterator("my.prop[0].value");
        assertEquals("my", indexed.getNextSegment());
        assertEquals("prop[0]", indexed.getNextSegment());
        assertEquals("value", indexed.getNextSegment());
        assertNull(indexed.getNextSegment());

        // Empty name should yield no segments
        NameIterator empty = new NameIterator("");
        assertNull(empty.getNextSegment());

        // Single segment without delimiters
        NameIterator single = new NameIterator("single");
        assertEquals("single", single.getNextSegment());
        assertNull(single.getNextSegment());
    }
}
