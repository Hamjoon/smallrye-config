package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link NameIterator#goToEnd()}.
 */
public class NameIterator_goToEnd_1_STest {

    @Test
    public void testGoToEnd() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Sanity‑check the iterator before moving it
        assertTrue("Iterator should have elements before goToEnd()", iterator.hasNext());

        // Move the iterator to the end of the name
        iterator.goToEnd();

        // After goToEnd() there must be no remaining elements
        assertFalse("Iterator should report no more elements after goToEnd()", iterator.hasNext());

        // The remaining part of the name should be an empty string
        assertEquals("Remaining name should be empty after goToEnd()", "", iterator.getRemaining());

        // Calling next() now must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after goToEnd() should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }
    }
}
