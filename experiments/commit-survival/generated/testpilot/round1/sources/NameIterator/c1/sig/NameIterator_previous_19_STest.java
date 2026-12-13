package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a simple dotted name
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // At the very beginning there is no previous element
        assertNull("previous() should return null before any next()", it.previous());

        // Advance two steps
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());

        // Now previous() should step back to the first element
        assertEquals("alpha", it.previous());

        // After moving back, next() should return the element we stepped back to
        assertEquals("beta", it.next());

        // Move to the last element
        assertEquals("gamma", it.next());

        // previous() should now return the element before the current one (beta)
        assertEquals("beta", it.previous());

        // Step back once more; should return the first element (alpha)
        assertEquals("alpha", it.previous());

        // And we are back at the start – another previous() yields null again
        assertNull("previous() should return null when at the start of the iterator", it.previous());
    }
}
