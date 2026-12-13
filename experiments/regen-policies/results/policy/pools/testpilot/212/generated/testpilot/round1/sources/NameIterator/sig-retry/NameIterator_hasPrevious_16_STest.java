package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_STest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("a.b.c");

        // Initially the iterator is positioned before the first element
        assertFalse("hasPrevious() should be false before any next()", iterator.hasPrevious());

        // Move forward one element
        assertTrue("hasNext() should be true before first next()", iterator.hasNext());
        iterator.next();                         // advance the iterator
        String first = iterator.get();           // retrieve the current element
        assertEquals("First element should be 'a'", "a", first);

        // After moving forward, there is a previous element
        assertTrue("hasPrevious() should be true after one next()", iterator.hasPrevious());

        // Move forward another element
        assertTrue("hasNext() should be true before second next()", iterator.hasNext());
        iterator.next();                         // advance again
        String second = iterator.get();          // retrieve the current element
        assertEquals("Second element should be 'b'", "b", second);

        // Still has a previous element
        assertTrue("hasPrevious() should remain true after second next()", iterator.hasPrevious());

        // Move back to the previous element
        iterator.previous();                     // move back
        String back = iterator.get();            // retrieve the element we moved back to
        assertEquals("previous() should return the element we moved back to ('b')", "b", back);

        // After moving back, we are positioned after the first element, still has previous
        assertTrue("hasPrevious() should still be true after one previous()", iterator.hasPrevious());

        // Move back again to the very start
        iterator.previous();                     // move back to the first element
        back = iterator.get();                   // retrieve the first element
        assertEquals("previous() should return the first element ('a')", "a", back);

        // Now we are before the first element again
        assertFalse("hasPrevious() should be false after returning to the start", iterator.hasPrevious());
    }
}
