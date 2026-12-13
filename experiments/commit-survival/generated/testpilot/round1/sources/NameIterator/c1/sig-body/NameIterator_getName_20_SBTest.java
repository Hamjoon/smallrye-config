package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a known name
        String expectedName = "my.prop";
        NameIterator iterator = new NameIterator(expectedName);

        // Act: retrieve the name via getName()
        String actualName = iterator.getName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("NameIterator#getName() should return the original name", expectedName, actualName);
    }
}
