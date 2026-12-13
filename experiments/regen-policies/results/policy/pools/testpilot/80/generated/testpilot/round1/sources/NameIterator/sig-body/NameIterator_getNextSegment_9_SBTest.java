package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_SBTest {

    @Test
    public void testGetNextSegment() {
        // Scenario 1: a name with two segments separated by a dot
        NameIterator iterator = new NameIterator("foo.bar");
        StringBuilder sb = new StringBuilder();

        // First segment
        iterator.getNextSegment(sb);
        assertEquals("foo", sb.toString());

        // Reset builder for the next segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("bar", sb.toString());

        // Scenario 2: a name with a single segment (no delimiter)
        NameIterator singleSegment = new NameIterator("baz");
        sb.setLength(0);
        singleSegment.getNextSegment(sb);
        assertEquals("baz", sb.toString());

        // Scenario 3: an empty name should yield an empty segment
        NameIterator empty = new NameIterator("");
        sb.setLength(0);
        empty.getNextSegment(sb);
        assertEquals("", sb.toString());
    }
}
