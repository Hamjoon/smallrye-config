package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SBTest {

    @Test
    public void testGetPosition() {
        // Create an iterator for a simple dot‑separated name
        NameIterator it = new NameIterator("a.b.c");

        // Initially the position should be at the start of the string (index 0)
        assertEquals("Initial position should be 0", 0, it.getPosition());

        // After the first call to next() the iterator should have moved past "a."
        // The expected index is 2 (character 'b')
        it.next();
        assertEquals("Position after first token should be 2", 2, it.getPosition());

        // After the second call to next() the iterator should have moved past "b."
        // The expected index is 4 (character 'c')
        it.next();
        assertEquals("Position after second token should be 4", 4, it.getPosition());

        // After the third call to next() the iterator reaches the end of the string
        // The expected index is the length of the original string (5)
        it.next();
        assertEquals("Position after last token should be length of the string", 5, it.getPosition());

        // No more tokens should be available
        assertFalse("Iterator should have no more elements", it.hasNext());
    }
}
