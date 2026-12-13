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
        it.next();                         // advance to first token
        assertEquals("a", it.getToken());  // verify token

        // Second token
        assertTrue(it.hasNext());
        it.next();                         // advance to second token
        assertEquals("b", it.getToken());  // verify token

        // Move back to the start of the second token
        it.previous();                     // step back to before "b"
        // The next call should return the same token again ("b")
        assertTrue(it.hasNext());
        it.next();
        assertEquals("b", it.getToken());

        // Move back once more – now we should be at the start of the first token
        it.previous();                     // step back to before "a"
        // The next call should return the first token ("a") again
        assertTrue(it.hasNext());
        it.next();
        assertEquals("a", it.getToken());

        // Verify that we can continue forward after moving back
        assertTrue(it.hasNext());
        it.next();
        assertEquals("b", it.getToken());

        assertTrue(it.hasNext());
        it.next();
        assertEquals("c", it.getToken());

        assertFalse(it.hasNext());
    }
}
