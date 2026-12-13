package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_goToStart_2_SBTest {

    @Test
    public void testGoToStart() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // Advance the iterator a couple of steps
        assertTrue(iterator.hasNext());
        assertEquals("first", iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals("second", iterator.next());

        // Now reset to the start
        iterator.goToStart();

        // After resetting, the iterator should behave as if it has never been used
        assertTrue(iterator.hasNext());
        assertEquals("first", iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals("second", iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals("third", iterator.next());

        // After consuming all elements, hasNext should be false
        assertFalse(iterator.hasNext());

        // Reset again to ensure goToStart works repeatedly
        iterator.goToStart();
        assertTrue(iterator.hasNext());
        assertEquals("first", iterator.next());
    }
}
