package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_SUTest {

    @Test
    public void testGetName() {
        // The name we will feed to the iterator
        final String originalName = "my.prop.name";

        // Create the iterator
        NameIterator iterator = new NameIterator(originalName);

        // The iterator should report the original name unchanged
        assertEquals("The iterator must return the original name", originalName, iterator.getName());

        // Iterate through all possible variations (if any) – the name should stay the same
        while (iterator.hasNext()) {
            iterator.next(); // advance, but we do not care about the value here
            assertEquals("The iterator must keep the original name after iteration", originalName, iterator.getName());
        }

        // After the iteration is exhausted the name must still be the original one
        assertEquals("After exhaustion the iterator must still return the original name", originalName, iterator.getName());
    }
}
