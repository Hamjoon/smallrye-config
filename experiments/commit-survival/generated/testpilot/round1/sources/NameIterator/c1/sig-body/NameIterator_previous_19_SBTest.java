package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_SBTest {

    @Test
    public void testPrevious() {
        // Create an iterator over a dotted name
        NameIterator it = new NameIterator("a.b.c");

        // First token
        assertTrue(it.hasNext());
        assertEquals("a", it.next());

        // Second token
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // Move back to the start of the second token
        it.previous();
        // The next call should return the same token again ("b")
        assertEquals("b", it.next());

        // Move back once more – now we should be at the start of the first token
        it.previous();
        // The next call should return the first token ("a") again
        assertEquals("a", it.next());

        // Verify that we can continue forward after moving back
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }
}
