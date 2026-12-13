package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_STest {

    @Test
    public void testGetPreviousStart() {
        // Create a NameIterator for a simple dotted name
        NameIterator iterator = new NameIterator("a.b.c");

        // First token ("a")
        assertTrue("Should have a first token", iterator.hasNext());
        iterator.next();
        // No previous token before the first one – the implementation returns 0 (start of the first token)
        assertEquals("Previous start before first token should be 0", 0, iterator.getPreviousStart());

        // Second token ("b")
        assertTrue("Should have a second token", iterator.hasNext());
        iterator.next();
        // The previous token ("a") starts at index 0
        assertEquals("Previous start before second token should be 0", 0, iterator.getPreviousStart());

        // Third token ("c")
        assertTrue("Should have a third token", iterator.hasNext());
        iterator.next();
        // The previous token ("b") starts at index 2 (after "a.")
        assertEquals("Previous start before third token should be 2", 2, iterator.getPreviousStart());

        // No more tokens
        assertFalse("Should have no more tokens", iterator.hasNext());
        // After the last token, getPreviousStart should still return the start of the previous token ("b")
        assertEquals("Previous start after iteration should remain the start of the previous token", 2, iterator.getPreviousStart());
    }
}
