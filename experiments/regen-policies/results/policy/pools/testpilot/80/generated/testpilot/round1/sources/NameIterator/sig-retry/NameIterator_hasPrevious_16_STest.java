package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_STest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("foo.bar.baz");

        // Initially the iterator points to the first element
        assertEquals("foo", it.getName());
        // At the very beginning there is no previous element
        assertFalse("hasPrevious() should be false before any navigation", it.hasPrevious());

        // Move forward once – now a previous element exists
        it.next(); // move to "bar"
        assertEquals("bar", it.getName());
        assertTrue("hasPrevious() should be true after one next()", it.hasPrevious());

        // Move forward a second time – still has a previous element
        it.next(); // move to "baz"
        assertEquals("baz", it.getName());
        assertTrue("hasPrevious() should remain true after subsequent next()", it.hasPrevious());

        // Move back one step – still has a previous element (the first one)
        it.previous(); // back to "bar"
        assertEquals("bar", it.getName());
        assertTrue("hasPrevious() should still be true after a previous()", it.hasPrevious());

        // Move back to the start – now there is no previous element again
        it.previous(); // back to "foo"
        assertEquals("foo", it.getName());
        assertFalse("hasPrevious() should be false after returning to the start", it.hasPrevious());
    }
}
