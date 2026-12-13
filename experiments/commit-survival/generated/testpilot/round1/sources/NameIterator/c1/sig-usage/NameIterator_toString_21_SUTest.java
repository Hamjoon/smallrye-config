package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_SUTest {

    @Test
    public void testToString() {
        // The name we will feed to the iterator
        final String originalName = "my.config.property";

        // Create the iterator – the public API of NameIterator provides a constructor that
        // accepts the full name to be iterated.
        NameIterator iterator = new NameIterator(originalName);

        // The toString() contract is to return the original name that was supplied at construction.
        assertEquals("toString() should return the original name before any iteration",
                originalName, iterator.toString());

        // Advance the iterator a few steps (if possible) and verify that toString() still
        // returns the original, unchanged name.
        if (iterator.hasNext()) {
            iterator.next(); // first segment
        }
        if (iterator.hasNext()) {
            iterator.next(); // second segment
        }

        assertEquals("toString() should continue to return the original name after iteration",
                originalName, iterator.toString());
    }
}
