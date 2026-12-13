package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_19_STest {

    @Test
    public void testGetName() {
        // Arrange: create a NameIterator with a known name
        String originalName = "my.prop_name";
        NameIterator iterator = new NameIterator(originalName);

        // Act & Assert: getName should return the original name
        assertEquals("The iterator should return the original name it was created with",
                originalName, iterator.getName());

        // (Optional) iterate through the name parts to ensure getName remains stable
        while (iterator.hasNext()) {
            iterator.next();
        }

        // Verify that getName still returns the original name after iteration
        assertEquals("After iteration, getName should still return the original name",
                originalName, iterator.getName());
    }
}
