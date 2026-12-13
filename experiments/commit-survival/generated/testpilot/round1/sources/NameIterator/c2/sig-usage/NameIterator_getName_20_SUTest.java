package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_SUTest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a known name
        final String originalName = "my.service.config.value";
        NameIterator iterator = new NameIterator(originalName);

        // Act: retrieve the name via getName()
        String retrievedName = iterator.getName();

        // Assert: the retrieved name must be exactly the original one
        assertEquals("NameIterator#getName() should return the original name supplied to the constructor",
                     originalName, retrievedName);
    }
}
