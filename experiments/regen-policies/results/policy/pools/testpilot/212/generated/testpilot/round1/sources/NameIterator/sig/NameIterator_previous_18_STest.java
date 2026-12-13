package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class NameIterator_previous_18_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a dotted name
        NameIterator it = NameIterator.of("first.second.third");

        // Move forward two elements
        assertEquals("first", it.next());
        assertEquals("second", it.next());

        // previous() should step back to the element just returned by next()
        assertEquals("second", it.previous());

        // another previous() should step back to the first element
        assertEquals("first", it.previous());

        // At the start of the iterator there is no previous element
        assertFalse(it.hasPrevious());

        // Calling previous() when no element is available should throw
        try {
            it.previous();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
