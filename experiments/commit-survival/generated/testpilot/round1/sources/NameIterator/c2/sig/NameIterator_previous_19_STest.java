package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // At the very beginning there is no previous element
        assertNull("previous() should return null before any next()", iterator.previous());

        // Advance two steps
        String first = iterator.next();   // "foo"
        String second = iterator.next();  // "bar"
        assertEquals("foo", first);
        assertEquals("bar", second);

        // Move back one step – should return the element we stepped over ("foo")
        String backOne = iterator.previous();
        assertEquals("foo", backOne);

        // Moving back again should now be at the start and return null
        assertNull("previous() should return null when already at the first element", iterator.previous());

        // After moving back to the start, next() should return the first element again
        String nextAgain = iterator.next();
        assertEquals("foo", nextAgain);
    }
}
