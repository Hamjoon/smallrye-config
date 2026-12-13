package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_19_SUTest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a known name
        String originalName = "my.prop_name";
        NameIterator iterator = new NameIterator(originalName);

        // Act: retrieve the name via getName()
        String retrievedName = iterator.getName();

        // Assert: the retrieved name must be exactly the original one
        assertEquals("The getName() method should return the original name supplied to the iterator",
                     originalName, retrievedName);

        // Additional check: after iterating over parts, getName() should still return the original name
        while (iterator.hasNext()) {
            iterator.next(); // consume parts
        }
        assertEquals("After iteration, getName() must still return the original name",
                     originalName, iterator.getName());
    }
}
