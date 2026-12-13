package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_SBTest {

    @Test
    public void testHasPrevious() {
        // Create an iterator over a simple dot‑separated name
        NameIterator iterator = new NameIterator("first.second");

        // Initially the iterator is positioned before the first element,
        // therefore hasPrevious() must be false.
        assertFalse("hasPrevious() should be false before any next()", iterator.hasPrevious());

        // Advance to the first element
        iterator.next();

        // After moving to the first element the internal position is 0 (> -1),
        // so hasPrevious() must now be true.
        assertTrue("hasPrevious() should be true after first next()", iterator.hasPrevious());

        // Advance to the second element
        iterator.next();

        // The position is now 1 (> -1), still true.
        assertTrue("hasPrevious() should remain true after subsequent next()", iterator.hasPrevious());
    }
}
