package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_SUTest {

    @Test
    public void testToStringReflectsOriginalName() {
        // The name we will feed to the iterator
        final String originalName = "my.config.property";

        // Create the iterator – the public API of NameIterator provides a constructor that
        // accepts the full name to be iterated.
        NameIterator iterator = new NameIterator(originalName);

        // The toString() implementation prefixes the current iteration state (e.g. "[*]")
        // but always ends with the original name. Verify that contract.
        assertTrue("toString() should contain the original name before any iteration",
                iterator.toString().endsWith(originalName));

        // Advance the iterator a few steps (if possible) and verify that toString() still
        // contains the original, unchanged name.
        if (iterator.hasNext()) {
            iterator.next(); // first segment
        }
        if (iterator.hasNext()) {
            iterator.next(); // second segment
        }

        assertTrue("toString() should continue to contain the original name after iteration",
                iterator.toString().endsWith(originalName));
    }
}
