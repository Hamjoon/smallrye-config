package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // Simple dot‑separated name
        NameIterator simple = new NameIterator("foo.bar");
        assertEquals("foo", simple.getNextSegment());
        assertEquals("bar", simple.getNextSegment());

        // Escaped dot (the backslash is interpreted by Java string literals)
        NameIterator escaped = new NameIterator("foo\\.bar.baz");
        assertEquals("foo.bar", escaped.getNextSegment());
        assertEquals("baz", escaped.getNextSegment());

        // Array index handling
        NameIterator array = new NameIterator("list[0].item");
        assertEquals("list[0]", array.getNextSegment());
        assertEquals("item", array.getNextSegment());

        // Verify that after the last segment getNextSegment returns null
        assertNull(simple.getNextSegment());
        assertNull(escaped.getNextSegment());
        assertNull(array.getNextSegment());
    }
}
