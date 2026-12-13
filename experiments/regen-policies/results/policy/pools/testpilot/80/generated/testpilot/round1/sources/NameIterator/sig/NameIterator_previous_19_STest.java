package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("a.b.c");

        // Move forward to the end of the iterator
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());

        // Now walk backwards using previous()
        assertEquals("c", it.previous());
        assertEquals("b", it.previous());
        assertEquals("a", it.previous());

        // At the start there is no previous element – should return null
        assertNull(it.previous());
    }
}
