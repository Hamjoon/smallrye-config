package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_SBTest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("first.second");

        // Initially the iterator is positioned before the first element,
        // therefore hasPrevious() must be false.
        assertFalse("hasPrevious() should be false before any next()", iterator.hasPrevious());

        // Move to the first element
        iterator.next();

        // After moving forward once, the internal position is 0,
        // so hasPrevious() must now be true.
        assertTrue("hasPrevious() should be true after one next()", iterator.hasPrevious());

        // Move to the second element
        iterator.next();

        // Position is now 1, still greater than -1
        assertTrue("hasPrevious() should remain true after second next()", iterator.hasPrevious());

        // Move back to the first element
        iterator.previous();

        // Position returns to 0, still true
        assertTrue("hasPrevious() should be true after one previous()", iterator.hasPrevious());

        // Move back to the start (before the first element)
        iterator.previous();

        // Position is now -1 again, so hasPrevious() must be false
        assertFalse("hasPrevious() should be false after returning to start", iterator.hasPrevious());
    }
}
