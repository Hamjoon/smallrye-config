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
        assertEquals("first", iterator.next());

        assertTrue("Iterator should have a second element", iterator.hasNext());
        assertEquals("second", iterator.next());

        // Now reset to the start
        iterator.goToStart();

        // After resetting, the iterator should again start from the first element
        assertTrue("Iterator should have a first element after goToStart()", iterator.hasNext());
        assertEquals("first", iterator.next());

        // And the whole sequence should be repeatable
        assertTrue(iterator.hasNext());
        assertEquals("second", iterator.next());

        assertTrue(iterator.hasNext());
        assertEquals("third", iterator.next());

        // No more elements should remain
        assertFalse("Iterator should be exhausted after traversing all parts", iterator.hasNext());
    }
}
