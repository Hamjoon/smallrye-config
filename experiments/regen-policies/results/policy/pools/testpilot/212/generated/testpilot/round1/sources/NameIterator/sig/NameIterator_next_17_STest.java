package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link NameIterator#next()}.
 */
public class NameIterator_next_17_STest {

    @Test
    public void testNext() {
        // Name with mixed indexed and non‑indexed parts
        NameIterator it = new NameIterator("foo[1].bar.baz[2]");

        // first part: "foo" with index 1
        assertTrue("Iterator should have a first element", it.hasNext());
        assertEquals("First segment name is incorrect", "foo", it.next());
        assertEquals("First segment index is incorrect", 1, it.getIndex());

        // second part: "bar" with no index
        assertTrue("Iterator should have a second element", it.hasNext());
        assertEquals("Second segment name is incorrect", "bar", it.next());
        assertEquals("Second segment index should be -1 when absent", -1, it.getIndex());

        // third part: "baz" with index 2
        assertTrue("Iterator should have a third element", it.hasNext());
        assertEquals("Third segment name is incorrect", "baz", it.next());
        assertEquals("Third segment index is incorrect", 2, it.getIndex());

        // No more elements left
        assertFalse("Iterator should be exhausted", it.hasNext());

        // Calling next() on an exhausted iterator must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on an exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
