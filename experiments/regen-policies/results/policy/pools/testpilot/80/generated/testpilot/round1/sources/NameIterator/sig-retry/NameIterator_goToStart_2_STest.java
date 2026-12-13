package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_goToStart_2_STest {

    @Test
    public void testGoToStart() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // Advance the iterator a couple of steps
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();
        assertEquals("first", iterator.getCurrent());

        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();
        assertEquals("second", iterator.getCurrent());

        // At this point we are not at the start any more
        assertTrue("Iterator should still have a third element", iterator.hasNext());

        // Reset to the start
        iterator.goToStart();

        // After resetting, the iterator should behave exactly as a fresh one
        assertTrue("After goToStart, iterator should have a first element again", iterator.hasNext());
        iterator.next();
        assertEquals("first", iterator.getCurrent());

        assertTrue("After goToStart, iterator should have a second element again", iterator.hasNext());
        iterator.next();
        assertEquals("second", iterator.getCurrent());

        assertTrue("After goToStart, iterator should have a third element again", iterator.hasNext());
        iterator.next();
        assertEquals("third", iterator.getCurrent());

        // No more elements should remain
        assertFalse("Iterator should be exhausted after consuming all elements", iterator.hasNext());
    }
}
