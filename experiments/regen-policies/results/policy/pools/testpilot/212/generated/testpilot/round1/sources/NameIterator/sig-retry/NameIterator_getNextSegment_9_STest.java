package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_STest {

    @Test
    public void testGetNextSegment() {
        // The name contains two different separators ('.' and '-')
        NameIterator iterator = new NameIterator("foo.bar-baz");

        // first segment
        StringBuilder sb = new StringBuilder();
        iterator.getNextSegment(sb);
        assertEquals("First segment should be 'foo'", "foo", sb.toString());

        // second segment
        sb.setLength(0);               // clear the builder before re‑using it
        iterator.getNextSegment(sb);
        assertEquals("Second segment should be 'bar'", "bar", sb.toString());

        // third segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("Third segment should be 'baz'", "baz", sb.toString());

        // after the last segment the builder should be cleared (empty)
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("No more segments – builder should be empty", "", sb.toString());
    }
}
