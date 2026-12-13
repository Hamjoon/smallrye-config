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
        it.next();                         // advance to the first token
        assertEquals("a", it.getToken());  // retrieve the token
        // Position points to the start of the token that was just returned
        assertEquals(0, it.getPosition());

        // Second token
        assertTrue(it.hasNext());
        it.next();
        assertEquals("b", it.getToken());
        // 'b' starts after "a." → index 2
        assertEquals(2, it.getPosition());

        // Third token
        assertTrue(it.hasNext());
        it.next();
        assertEquals("c", it.getToken());
        // 'c' starts after "a.b." → index 4
        assertEquals(4, it.getPosition());

        // No more tokens
        assertFalse(it.hasNext());
    }
}
