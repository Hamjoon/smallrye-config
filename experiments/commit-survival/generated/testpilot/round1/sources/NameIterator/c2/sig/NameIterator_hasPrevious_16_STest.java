package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_STest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a dotted name with three parts
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // At the very beginning there is no previous element
        assertFalse("hasPrevious should be false before any next()", iterator.hasPrevious());

        // After moving forward once, a previous element becomes available
        assertEquals("foo", iterator.next());
        assertTrue("hasPrevious should be true after one next()", iterator.hasPrevious());

        // Move forward to the end
        assertEquals("bar", iterator.next());
        assertEquals("baz", iterator.next());
        assertTrue("hasPrevious should be true at the end of the iterator", iterator.hasPrevious());

        // Walk backwards to the start, checking hasPrevious each step
        assertEquals("baz", iterator.previous()); // now at index 2
        assertTrue("hasPrevious should still be true after one previous()", iterator.hasPrevious());

        assertEquals("bar", iterator.previous()); // now at index 1
        assertTrue("hasPrevious should still be true after two previous()", iterator.hasPrevious());

        assertEquals("foo", iterator.previous()); // now at index 0 (start)
        assertFalse("hasPrevious should be false after returning to the start", iterator.hasPrevious());

        // Additional sanity check with a single‑element name
        NameIterator single = new NameIterator("single");
        assertFalse("single-element iterator should start with hasPrevious false", single.hasPrevious());
        assertEquals("single", single.next());
        assertTrue("single-element iterator should have previous after next()", single.hasPrevious());
        assertEquals("single", single.previous());
        assertFalse("single-element iterator should be back to start, hasPrevious false", single.hasPrevious());
    }
}
