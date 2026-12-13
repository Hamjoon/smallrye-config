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
        // A typical dotted name with an indexed segment
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // Verify that the iterator initially has elements to iterate over
        assertTrue("Iterator should have a next element before goToEnd()", iterator.hasNext());

        // Move the iterator to the end of the name
        iterator.goToEnd();

        // After moving to the end, there must be no further elements
        assertFalse("Iterator should report no next element after goToEnd()", iterator.hasNext());

        // The current element should be null (or empty) because we are past the last token
        // The contract of NameIterator is that getCurrent() returns null when positioned past the end
        assertNull("Current token should be null after goToEnd()", iterator.getCurrent());

        // Calling next() when there is no next element must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after goToEnd() should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // Re‑position the iterator to the start and ensure goToEnd works again
        iterator = new NameIterator("single");
        iterator.goToEnd();
        assertFalse("Single‑token iterator should also report no next after goToEnd()", iterator.hasNext());
        assertNull("Current token should be null for a single‑token name after goToEnd()", iterator.getCurrent());
    }
}
