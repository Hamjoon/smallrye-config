package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasNext_15_STest {

    @Test
    public void testHasNext() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // Initially there are elements to iterate over
        assertTrue("hasNext() should be true before any element is consumed", iterator.hasNext());

        // Consume the first element
        iterator.next();
        assertTrue("hasNext() should still be true after consuming one element", iterator.hasNext());

        // Consume the second element
        iterator.next();
        assertTrue("hasNext() should still be true after consuming two elements", iterator.hasNext());

        // Consume the last element
        iterator.next();
        // Now the iterator should be exhausted
        assertFalse("hasNext() should be false after all elements are consumed", iterator.hasNext());

        // Edge case: an empty name should produce no elements
        NameIterator emptyIterator = new NameIterator("");
        assertFalse("hasNext() should be false for an empty name", emptyIterator.hasNext());
    }
}
