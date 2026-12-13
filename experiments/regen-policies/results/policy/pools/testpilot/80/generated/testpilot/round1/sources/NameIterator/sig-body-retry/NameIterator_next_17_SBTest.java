package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_next_17_SBTest {

    @Test
    public void testNext() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // The iterator should start on the first segment
        assertEquals("first", iterator.next());

        // Advance to the second segment
        assertTrue(iterator.hasNext());
        assertEquals("second", iterator.next());

        // Advance to the third (last) segment
        assertTrue(iterator.hasNext());
        assertEquals("third", iterator.next());

        // After the last segment there should be no further elements
        assertFalse(iterator.hasNext());
    }
}
