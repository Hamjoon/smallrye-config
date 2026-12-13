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
        // Arrange: create an iterator over a dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // Pre‑condition: the iterator should have elements to iterate over
        assertTrue("Iterator should have a next element before goToEnd()", iterator.hasNext());

        // Act: move the iterator to the end
        iterator.goToEnd();

        // Assert: after goToEnd() the iterator must report no further elements
        assertFalse("Iterator should report no next element after goToEnd()", iterator.hasNext());

        // Assert: calling next() now must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after goToEnd() should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // Assert: getCurrent() should return null (or empty) after reaching the end.
        // The exact contract of getCurrent() is not documented here, but most implementations
        // return null when the iterator is positioned past the last token.
        assertNull("getCurrent() should return null after goToEnd()", iterator.getCurrent());
    }
}
