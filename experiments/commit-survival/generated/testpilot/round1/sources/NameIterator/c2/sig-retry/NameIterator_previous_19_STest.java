package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_STest {

    @Test
    public void testPrevious() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // At the very beginning there is no current element
        assertNull("current() should be null before any next()", iterator.getCurrent());

        // Advance two steps
        iterator.next();                     // moves to "foo"
        String first = iterator.getCurrent(); // "foo"
        iterator.next();                     // moves to "bar"
        String second = iterator.getCurrent(); // "bar"

        assertEquals("foo", first);
        assertEquals("bar", second);

        // Move back one step – should return the element we stepped over ("foo")
        iterator.previous();                 // moves back to "foo"
        String backOne = iterator.getCurrent();
        assertEquals("foo", backOne);

        // Moving back again should now be at the start and return null
        iterator.previous();                 // moves before the first element
        assertNull("current() should be null when already at the first element", iterator.getCurrent());

        // After moving back to the start, next() should return the first element again
        iterator.next();                     // moves to "foo" again
        String nextAgain = iterator.getCurrent();
        assertEquals("foo", nextAgain);
    }
}
