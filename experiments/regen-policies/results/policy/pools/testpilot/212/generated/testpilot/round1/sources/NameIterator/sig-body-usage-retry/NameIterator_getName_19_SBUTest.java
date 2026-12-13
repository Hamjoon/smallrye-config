package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_19_SBUTest {

    @Test
    public void testGetName() {
        // Create the NameIterator with a known name.
        // The available constructors are (String, boolean) and (String, int);
        // the second argument is not relevant for the getName() behavior,
        // so we can pass any suitable dummy value (e.g., false).
        String expectedName = "myConfigSource";
        NameIterator nameIterator = new NameIterator(expectedName, false);

        // Verify that getName() returns the name supplied at construction time.
        assertEquals("The NameIterator should return the name it was constructed with",
                     expectedName, nameIterator.getName());
    }
}
