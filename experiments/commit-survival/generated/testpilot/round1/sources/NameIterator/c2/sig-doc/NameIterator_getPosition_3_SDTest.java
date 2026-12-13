package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SDTest {

    @Test
    public void testGetPosition() {
        // Create a NameIterator for a simple name
        NameIterator iterator = new NameIterator("abc");

        // At construction the cursor should be before the first character
        assertEquals("Initial position should be -1 (beginning)", -1, iterator.getPosition());

        // Move forward one step
        assertTrue("Iterator should have a next element", iterator.hasNext());
        iterator.next();
        assertEquals("After one next() the position should be 0 (first character)", 0, iterator.getPosition());

        // Move to the end of the string
        while (iterator.hasNext()) {
            iterator.next();
        }
        // After consuming all characters the cursor should be at the end (length of the string)
        assertEquals("After iterating to the end the position should be name length (3)", 3, iterator.getPosition());

        // Move one step back
        assertTrue("Iterator should have a previous element at the end", iterator.hasPrevious());
        iterator.previous();
        assertEquals("After one previous() the position should be length-1 (2)", 2, iterator.getPosition());
    }
}
