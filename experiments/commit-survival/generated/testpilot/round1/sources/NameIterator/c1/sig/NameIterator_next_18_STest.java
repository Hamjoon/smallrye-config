package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link NameIterator#next(int)}.
 */
public class NameIterator_next_18_STest {

    @Test
    public void testNext() {
        // Create an iterator over a dotted name with four segments
        NameIterator it = new NameIterator("alpha.beta.gamma.delta");

        // The iterator should start at the first segment
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next()); // consume first segment

        // Skip the next two segments (beta and gamma) using next(int)
        it.next(2);

        // The next call to next() must now return the last segment
        assertTrue(it.hasNext());
        assertEquals("delta", it.next());

        // No more segments should be left
        assertFalse(it.hasNext());

        // Verify that calling next() when no segments remain throws the expected exception
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() with no remaining segments");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // Verify that calling next(0) does not change the iterator state
        NameIterator itZero = new NameIterator("one.two");
        itZero.next(0); // should be a no‑op
        assertTrue(itZero.hasNext());
        assertEquals("one", itZero.next());
        assertEquals("two", itZero.next());
        assertFalse(itZero.hasNext());

        // Verify that a negative argument is rejected (implementation throws IllegalArgumentException)
        NameIterator itNeg = new NameIterator("x.y");
        try {
            itNeg.next(-1);
            fail("Expected IllegalArgumentException for negative segment count");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
