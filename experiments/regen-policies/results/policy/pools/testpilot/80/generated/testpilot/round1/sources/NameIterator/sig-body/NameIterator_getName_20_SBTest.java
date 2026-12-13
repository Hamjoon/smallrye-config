package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a known name
        String originalName = "my.prop[0].value";
        NameIterator iterator = new NameIterator(originalName);

        // Act: retrieve the name via getName()
        String retrievedName = iterator.getName();

        // Assert: the retrieved name must be exactly the one supplied at construction
        assertEquals("The getName() method should return the original name supplied to the iterator",
                     originalName, retrievedName);
    }
}
