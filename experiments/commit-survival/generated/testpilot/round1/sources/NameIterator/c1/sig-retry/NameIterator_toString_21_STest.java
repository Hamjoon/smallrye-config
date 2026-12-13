package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_STest {

    @Test
    public void testToString() {
        // Arrange: create a NameIterator with a known name
        String originalName = "my.prop.name";
        NameIterator iterator = new NameIterator(originalName);

        // Act & Assert: toString should return the original name prefixed with a star
        // (this is the current behaviour of NameIterator#toString)
        assertEquals("toString should return the original name prefixed with a star before iteration",
                "*" + originalName, iterator.toString());

        // Iterate a couple of elements
        if (iterator.hasNext()) {
            iterator.next(); // "my"
        }
        if (iterator.hasNext()) {
            iterator.next(); // "prop"
        }

        // Assert: toString must still return the original name prefixed with a star after iteration
        assertEquals("toString should remain the original name prefixed with a star after iteration",
                "*" + originalName, iterator.toString());
    }
}
