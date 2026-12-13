package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_STest {

    @Test
    public void testToStringContainsOriginalName() {
        // Normal name
        String name = "my.prop-name";
        NameIterator iterator = new NameIterator(name);

        // The string representation should contain the original name before any iteration
        assertTrue("toString should contain the original name before iteration",
                iterator.toString().endsWith(name));

        // Iterate through all parts
        while (iterator.hasNext()) {
            iterator.next();
        }

        // After iteration the representation should still contain the original name
        assertTrue("toString should contain the original name after iteration",
                iterator.toString().endsWith(name));
    }

    @Test
    public void testEmptyName() {
        // Empty name
        NameIterator emptyIterator = new NameIterator("");
        // For an empty name the iterator's string representation is just the marker
        assertEquals("[]", emptyIterator.toString());
    }
}
