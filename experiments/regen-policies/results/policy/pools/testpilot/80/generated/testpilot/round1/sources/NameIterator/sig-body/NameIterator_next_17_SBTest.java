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
        assertEquals("first", iterator.getCurrent());

        // Advance to the second segment
        iterator.next();
        assertEquals("second", iterator.getCurrent());

        // Advance to the third (last) segment
        iterator.next();
        assertEquals("third", iterator.getCurrent());

        // After the last segment there should be no further elements
        assertFalse(iterator.hasNext());
    }
}
