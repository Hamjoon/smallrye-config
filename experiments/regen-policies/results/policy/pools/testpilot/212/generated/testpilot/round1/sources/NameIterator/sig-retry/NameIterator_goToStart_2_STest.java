package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_goToStart_2_STest {

    @Test
    public void testGoToStart() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // Advance the iterator two steps
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                         // advance
        assertEquals("first", iterator.getCurrent());

        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                         // advance
        assertEquals("second", iterator.getCurrent());

        // Now reset to the start
        iterator.goToStart();

        // After resetting, the iterator should again start from the first element
        assertTrue("Iterator should have a first element after goToStart()", iterator.hasNext());
        iterator.next();                         // advance
        assertEquals("first", iterator.getCurrent());

        // And the whole sequence should be repeatable
        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("second", iterator.getCurrent());

        assertTrue(iterator.hasNext());
        iterator.next();
        assertEquals("third", iterator.getCurrent());

        // No more elements should remain
        assertFalse("Iterator should be exhausted after traversing all parts", iterator.hasNext());
    }
}
