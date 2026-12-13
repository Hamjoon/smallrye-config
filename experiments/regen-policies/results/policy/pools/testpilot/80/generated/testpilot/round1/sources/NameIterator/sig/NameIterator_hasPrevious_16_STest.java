package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_STest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("foo.bar.baz");

        // At the very beginning there is no previous element
        assertFalse("hasPrevious() should be false before any navigation", it.hasPrevious());

        // Move forward once – now a previous element exists
        assertEquals("foo", it.next());
        assertTrue("hasPrevious() should be true after one next()", it.hasPrevious());

        // Move forward a second time – still has a previous element
        assertEquals("bar", it.next());
        assertTrue("hasPrevious() should remain true after subsequent next()", it.hasPrevious());

        // Move back one step – still has a previous element (the first one)
        assertEquals("bar", it.previous());
        assertTrue("hasPrevious() should still be true after a previous()", it.hasPrevious());

        // Move back to the start – now there is no previous element again
        assertEquals("foo", it.previous());
        assertFalse("hasPrevious() should be false after returning to the start", it.hasPrevious());
    }
}
