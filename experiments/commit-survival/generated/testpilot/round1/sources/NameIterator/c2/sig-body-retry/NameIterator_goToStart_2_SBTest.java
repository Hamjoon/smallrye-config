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
        iterator.next();
        assertEquals("first", iterator.getCurrent());

        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("second", iterator.getCurrent());

        // Now reset to the start
        iterator.goToStart();

        // After resetting, the iterator should behave as if it has never been used
        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("first", iterator.getCurrent());

        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("second", iterator.getCurrent());

        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("third", iterator.getCurrent());

        // After consuming all elements, hasNext should be false
        assertFalse(iterator.hasNext());

        // Reset again to ensure goToStart works repeatedly
        iterator.goToStart();
        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("first", iterator.getCurrent());
    }
}
