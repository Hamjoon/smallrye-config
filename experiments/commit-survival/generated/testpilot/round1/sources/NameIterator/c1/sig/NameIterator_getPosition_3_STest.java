package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_STest {

    @Test
    public void testGetPosition() {
        // Simple dotted name
        NameIterator it = new NameIterator("a.b.c");

        // Before any iteration the position should be at the start of the string (0)
        assertEquals(0, it.getPosition());

        // First token
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        // Position points to the start of the token that was just returned
        assertEquals(0, it.getPosition());

        // Second token
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        // 'b' starts after "a." → index 2
        assertEquals(2, it.getPosition());

        // Third token
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        // 'c' starts after "a.b." → index 4
        assertEquals(4, it.getPosition());

        // No more tokens
        assertFalse(it.hasNext());
    }
}
