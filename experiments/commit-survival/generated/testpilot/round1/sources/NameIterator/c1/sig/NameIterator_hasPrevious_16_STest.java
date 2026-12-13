package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_STest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a dotted name with three parts
        NameIterator it = new NameIterator("a.b.c");

        // At the very beginning there is no previous element
        assertFalse("hasPrevious() should be false before any navigation", it.hasPrevious());

        // Move forward one element
        assertTrue("hasNext() should be true before first next()", it.hasNext());
        it.next();

        // After moving forward, a previous element now exists
        assertTrue("hasPrevious() should be true after one next()", it.hasPrevious());

        // Advance to the end of the iterator
        while (it.hasNext()) {
            it.next();
        }

        // Even at the end, there are previous elements
        assertTrue("hasPrevious() should be true at the end of the iterator", it.hasPrevious());

        // Step back one element
        it.previous();

        // Still have previous elements because we are not at the first element
        assertTrue("hasPrevious() should remain true after moving back once", it.hasPrevious());

        // Walk back to the very start
        while (it.hasPrevious()) {
            it.previous();
        }

        // Now we are at the start again; no previous element should be available
        assertFalse("hasPrevious() should be false after returning to the start", it.hasPrevious());
    }
}
