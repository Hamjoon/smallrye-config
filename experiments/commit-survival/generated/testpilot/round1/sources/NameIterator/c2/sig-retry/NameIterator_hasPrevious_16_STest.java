package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasPrevious_16_STest {

    @Test
    public void testHasPrevious() {
        // Create an iterator for a dotted name with three parts
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // At the very beginning there is no previous element
        assertFalse("hasPrevious should be false before any next()", iterator.hasPrevious());

        // After moving forward once, a previous element becomes available
        iterator.next();                     // move to "foo"
        assertEquals("foo", iterator.getName());
        assertTrue("hasPrevious should be true after one next()", iterator.hasPrevious());

        // Move forward to the end
        iterator.next();                     // move to "bar"
        assertEquals("bar", iterator.getName());
        iterator.next();                     // move to "baz"
        assertEquals("baz", iterator.getName());
        assertTrue("hasPrevious should be true at the end of the iterator", iterator.hasPrevious());

        // Walk backwards to the start, checking hasPrevious each step
        iterator.previous();                 // back to "baz"
        assertEquals("baz", iterator.getName());
        assertTrue("hasPrevious should still be true after one previous()", iterator.hasPrevious());

        iterator.previous();                 // back to "bar"
        assertEquals("bar", iterator.getName());
        assertTrue("hasPrevious should still be true after two previous()", iterator.hasPrevious());

        iterator.previous();                 // back to "foo"
        assertEquals("foo", iterator.getName());
        assertFalse("hasPrevious should be false after returning to the start", iterator.hasPrevious());

        // Additional sanity check with a single‑element name
        NameIterator single = new NameIterator("single");
        assertFalse("single-element iterator should start with hasPrevious false", single.hasPrevious());

        single.next();                       // move to "single"
        assertEquals("single", single.getName());
        assertTrue("single-element iterator should have previous after next()", single.hasPrevious());

        single.previous();                   // back to start
        assertEquals("single", single.getName());
        assertFalse("single-element iterator should be back to start, hasPrevious false", single.hasPrevious());
    }
}
