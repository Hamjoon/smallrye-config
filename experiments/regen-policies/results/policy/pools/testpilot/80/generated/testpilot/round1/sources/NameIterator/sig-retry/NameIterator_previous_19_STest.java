package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("a.b.c");

        // Move forward to the end of the iterator, checking the current element after each move
        it.next();
        assertEquals("a", it.getName());

        it.next();
        assertEquals("b", it.getName());

        it.next();
        assertEquals("c", it.getName());

        // Now walk backwards using previous(), checking the current element after each move
        it.previous();
        assertEquals("b", it.getName());

        it.previous();
        assertEquals("a", it.getName());

        // At the start there is no previous element – hasPrevious() should be false
        assertFalse(it.hasPrevious());

        // The iterator is positioned before the first element, so getName() should return null
        assertNull(it.getName());
    }
}
