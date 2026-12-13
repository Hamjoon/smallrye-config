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

        // Act & Assert: toString should contain the original name before any iteration
        assertTrue("toString() must contain the original name before iteration",
                iterator.toString().endsWith(originalName));

        // Consume one element (if any) to ensure toString is not affected by iteration state
        if (iterator.hasNext()) {
            iterator.next();
        }

        // Assert again: toString should still contain the original name after iteration
        assertTrue("toString() must contain the original name after iteration",
                iterator.toString().endsWith(originalName));
    }
}
