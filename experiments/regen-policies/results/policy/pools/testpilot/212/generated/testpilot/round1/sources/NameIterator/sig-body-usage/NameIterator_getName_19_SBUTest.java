package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class NameIterator_getName_19_SBUTest {

    @Test
    public void testGetName() {
        // Prepare a simple list of property names
        List<String> propertyNames = Arrays.asList("prop.one", "prop.two", "prop.three");
        Iterator<String> iterator = propertyNames.iterator();

        // Create the NameIterator with a known name
        String expectedName = "myConfigSource";
        NameIterator nameIterator = new NameIterator(expectedName, iterator);

        // Verify that getName() returns the name supplied at construction time
        assertEquals("The NameIterator should return the name it was constructed with",
                     expectedName, nameIterator.getName());
    }
}
