package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

/**
 * Tests for {@link NameIterator#goToEnd()}.
 */
public class NameIterator_goToEnd_1_STest {

    @Test
    public void testGoToEnd() {
        // Create an iterator with a typical dotted name
        NameIterator it = new NameIterator("foo.bar.baz");

        // Verify that the iterator starts with a first element
        assertTrue("Iterator should have a first element", it.hasNext());

        // Advance to the first segment and check its value
        it.next();                         // move to first segment
        assertEquals("First segment should be 'foo'", "foo", it.getCurrent());

        // Move the iterator to the end
        it.goToEnd();

        // After goToEnd() there must be no further elements
        assertFalse("Iterator should report no more elements after goToEnd()", it.hasNext());

        // next() should now throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() after goToEnd() should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // Also verify that calling goToEnd() on a fresh iterator with a single segment works
        NameIterator single = new NameIterator("single");
        single.goToEnd();
        assertFalse("Single‑segment iterator should have no elements after goToEnd()", single.hasNext());

        // And on an empty name
        NameIterator empty = new NameIterator("");
        empty.goToEnd();
        assertFalse("Empty iterator should have no elements after goToEnd()", empty.hasNext());
    }
}
