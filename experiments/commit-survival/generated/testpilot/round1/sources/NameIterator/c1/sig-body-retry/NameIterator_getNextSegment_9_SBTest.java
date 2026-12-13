package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_SBTest {

    @Test
    public void testGetNextSegment() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("first.second.third");
        StringBuilder sb = new StringBuilder();

        // First segment
        iterator.getNextSegment(sb);
        assertEquals("first", sb.toString());

        // Advance to the next segment
        iterator.next(); // moves the iterator forward

        // Reset the builder and fetch the second segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("second", sb.toString());

        // Advance to the next segment
        iterator.next(); // moves the iterator forward

        // Reset again and fetch the third (last) segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("third", sb.toString());
    }
}
