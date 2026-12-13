package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a NameIterator with a known name
        String originalName = "my.prop.name";
        NameIterator iterator = new NameIterator(originalName);

        // Act & Assert: toString should return the original name before any iteration
        assertEquals("toString() must return the original name before iteration",
                originalName, iterator.toString());

        // Consume one element (if any) to ensure toString is not affected by iteration state
        if (iterator.hasNext()) {
            iterator.next();
        }

        // Assert again: toString should still return the original name after iteration
        assertEquals("toString() must remain the original name after iteration",
                originalName, iterator.toString());
    }
}
