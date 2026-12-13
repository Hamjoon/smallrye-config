package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_STest {

    @Test
    public void testGetNextSegment() {
        // A name that contains dot‑separated parts and an indexed segment
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment before the first dot
        String first = iterator.getNextSegment();
        assertEquals("foo", first);

        // Second segment between the first and second dot
        String second = iterator.getNextSegment();
        assertEquals("bar", second);

        // Indexed segment – the brackets are stripped, leaving only the index
        String third = iterator.getNextSegment();
        assertEquals("0", third);

        // Final segment after the last dot
        String fourth = iterator.getNextSegment();
        assertEquals("baz", fourth);

        // No more segments – the iterator should return null
        String fifth = iterator.getNextSegment();
        assertNull(fifth);
    }
}
