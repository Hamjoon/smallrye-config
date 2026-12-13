package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_SBTest {

    @Test
    public void testHasPrevious() {
        // Create an iterator over a dotted name with several segments
        NameIterator iterator = new NameIterator("first.second.third");

        // Initially the iterator is positioned before the first element (pos == -1)
        // therefore hasPrevious() must return false
        assertFalse("hasPrevious() should be false before any next()", iterator.hasPrevious());

        // Advance to the first element
        iterator.next();
        // Now the internal position is 0, so hasPrevious() should be true
        assertTrue("hasPrevious() should be true after moving to first element", iterator.hasPrevious());

        // Advance to the second element
        iterator.next();
        // Position is now 1, still greater than -1
        assertTrue("hasPrevious() should remain true after subsequent next()", iterator.hasPrevious());

        // Move back using previous() (if supported) and verify again
        if (iterator.hasPrevious()) {
            iterator.previous(); // move back to first element
            assertTrue("hasPrevious() should still be true after moving back", iterator.hasPrevious());
        }
    }
}
