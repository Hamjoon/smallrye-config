package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_SBTest {

    @Test
    public void testHasPrevious() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("a.b.c");

        // Initially the iterator is positioned before the first element
        assertFalse("hasPrevious() should be false before any next()", iterator.hasPrevious());

        // Move to the first element
        assertTrue("hasNext() should be true before first next()", iterator.hasNext());
        iterator.next();
        assertTrue("hasPrevious() should be true after first next()", iterator.hasPrevious());

        // Move to the second element
        iterator.next();
        assertTrue("hasPrevious() should remain true after second next()", iterator.hasPrevious());

        // Move to the third (last) element
        iterator.next();
        assertTrue("hasPrevious() should remain true after third next()", iterator.hasPrevious());

        // After the last element there is no next, but previous still exists
        assertFalse("hasNext() should be false after last element", iterator.hasNext());
        assertTrue("hasPrevious() should still be true after last element", iterator.hasPrevious());

        // Step backwards once – still not before the first element
        iterator.previous();
        assertTrue("hasPrevious() should still be true after one previous()", iterator.hasPrevious());

        // Step backwards to the first element (still not before the first element)
        iterator.previous(); // now positioned at the first token
        assertTrue("hasPrevious() should still be true when positioned at the first element", iterator.hasPrevious());

        // One more step backwards moves the iterator before the first element
        iterator.previous(); // now positioned before the first token
        assertFalse("hasPrevious() should be false when positioned before the first element", iterator.hasPrevious());
    }
}
