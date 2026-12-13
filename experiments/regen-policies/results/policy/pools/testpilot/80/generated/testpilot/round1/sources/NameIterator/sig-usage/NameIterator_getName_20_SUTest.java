package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_SUTest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a representative configuration name
        String originalName = "my.service.config_value";
        NameIterator iterator = new NameIterator(originalName);

        // Act: retrieve the name via the method under test
        String retrievedName = iterator.getName();

        // Assert: the returned name must be exactly the one supplied to the iterator
        assertEquals("The NameIterator should return the original name unchanged", originalName, retrievedName);
    }
}
