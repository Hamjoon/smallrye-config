package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_SBTest {

    @Test
    public void testPrevious() {
        // Create an iterator over a dotted name
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // Advance to the first token and verify it
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());

        // Advance to the second token and verify it
        assertTrue(it.hasNext());
        assertEquals("beta", it.next());

        // Move the iterator back to the start of the second token
        it.previous();

        // The next call should return the same second token again
        assertTrue(it.hasNext());
        assertEquals("beta", it.next());

        // Move back twice: first to the start of "beta", then to the start of "alpha"
        it.previous(); // back to start of "beta"
        it.previous(); // back to start of "alpha"

        // The next call should now return the first token again
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
    }
}
