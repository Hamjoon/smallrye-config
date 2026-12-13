package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_SBUTest {

    @Test
    public void testGetName() {
        // The name we will feed to the iterator
        final String originalName = "my.prop.name";

        // Create the iterator
        NameIterator iterator = new NameIterator(originalName);

        // getName() must return the original name immediately after construction
        assertEquals("Name should be the one supplied to the constructor", originalName, iterator.getName());

        // Consume the first token and verify that getName() still returns the original name
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        iterator.next(); // advance to the first token
        assertEquals("First token should be 'my'", "my", iterator.getToken());
        assertEquals("Name must stay unchanged after iteration", originalName, iterator.getName());

        // Consume the remaining tokens
        while (iterator.hasNext()) {
            iterator.next();
        }

        // Even after the iterator is exhausted, getName() must still return the original name
        assertEquals("Name must remain unchanged after full consumption", originalName, iterator.getName());
    }
}
