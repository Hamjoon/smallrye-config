package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a simple dotted name
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // At the very beginning there is no previous element, and the current value is null
        it.previous();                     // move back – should be a no‑op
        assertNull("previous() should leave iterator with no current element", it.get());

        // Advance two steps
        it.next();
        assertEquals("alpha", it.get());

        it.next();
        assertEquals("beta", it.get());

        // Now previous() should step back to the first element
        it.previous();
        assertEquals("alpha", it.get());

        // After moving back, next() should return the element we stepped back to
        it.next();
        assertEquals("beta", it.get());

        // Move to the last element
        it.next();
        assertEquals("gamma", it.get());

        // previous() should now return the element before the current one (beta)
        it.previous();
        assertEquals("beta", it.get());

        // Step back once more; should return the first element (alpha)
        it.previous();
        assertEquals("alpha", it.get());

        // And we are back at the start – another previous() yields no current element
        it.previous();
        assertNull("previous() should return null when at the start of the iterator", it.get());
    }
}
