package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_SBTest {

    @Test
    public void testGetNextSegment() {
        // Simple dot‑separated name
        NameIterator simple = new NameIterator("foo.bar");
        assertEquals("foo", simple.next());               // first segment
        assertEquals("bar", simple.next());               // second segment

        // Escaped dot (the backslash is interpreted by Java string literals)
        NameIterator escaped = new NameIterator("foo\\.bar.baz");
        assertEquals("foo.bar", escaped.next());          // escaped dot is part of the segment
        assertEquals("baz", escaped.next());              // next segment after the escaped dot

        // Array index handling
        NameIterator array = new NameIterator("list[0].item");
        assertEquals("list[0]", array.next());            // array element as a segment
        assertEquals("item", array.next());               // following segment

        // Verify that after the last segment getNextSegment returns null
        assertNull(simple.getNextSegment());
        assertNull(escaped.getNextSegment());
        assertNull(array.getNextSegment());
    }
}
