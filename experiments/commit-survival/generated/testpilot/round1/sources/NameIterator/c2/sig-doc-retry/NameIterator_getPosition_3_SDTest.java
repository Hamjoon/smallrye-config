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

        // Move forward one step – for a plain string the iterator returns the whole
        // remaining segment in one call, therefore the position jumps to the end.
        assertTrue("Iterator should have a next element", iterator.hasNext());
        iterator.next();
        assertEquals("After one next() the position should be at the end of the string (length 3)",
                3, iterator.getPosition());

        // The iterator is already at the end, so the loop does not advance further.
        while (iterator.hasNext()) {
            iterator.next();
        }
        // Position should still be at the end.
        assertEquals("After iterating to the end the position should still be name length (3)",
                3, iterator.getPosition());

        // Move one step back – now we are positioned on the last character.
        assertTrue("Iterator should have a previous element at the end", iterator.hasPrevious());
        iterator.previous();
        assertEquals("After one previous() the position should be length‑1 (2)",
                2, iterator.getPosition());
    }
}
