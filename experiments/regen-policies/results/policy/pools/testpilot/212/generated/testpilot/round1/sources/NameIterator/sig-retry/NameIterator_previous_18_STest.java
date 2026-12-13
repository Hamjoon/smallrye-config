package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Test the {@link NameIterator#previous()} behaviour.
 *
 * The original test used a non‑existent {@code of(String)} factory method and
 * assumed that {@code next()} / {@code previous()} returned the current token.
 * In the current SmallRye Config implementation those methods are {@code void}
 * and the current token is obtained via {@link NameIterator#current()}.
 * This test has been rewritten to use the actual API while keeping the
 * original intent.
 */
public class NameIterator_previous_18_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a dotted name.  The constructor is package‑private,
        // but the test lives in the same package, so it can be accessed directly.
        NameIterator it = new NameIterator("first.second.third");

        // Move forward two elements
        assertTrue("first element should be reachable", it.next());
        assertEquals("first", it.current());

        assertTrue("second element should be reachable", it.next());
        assertEquals("second", it.current());

        // previous() should step back to the element just returned by next()
        assertTrue("should be able to step back to second", it.previous());
        assertEquals("second", it.current());

        // another previous() should step back to the first element
        assertTrue("should be able to step back to first", it.previous());
        assertEquals("first", it.current());

        // At the start of the iterator there is no previous element
        assertFalse("no previous element should be available", it.hasPrevious());

        // Calling previous() when no element is available should throw
        try {
            it.previous();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
