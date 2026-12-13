package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_STest {

    @Test
    public void testToString() {
        // Normal name
        String name = "my.prop-name";
        NameIterator iterator = new NameIterator(name);
        // toString should return the original name before iteration
        assertEquals(name, iterator.toString());

        // Iterate through all parts and ensure toString still returns the original name
        while (iterator.hasNext()) {
            iterator.next();
        }
        assertEquals(name, iterator.toString());

        // Empty name
        NameIterator emptyIterator = new NameIterator("");
        assertEquals("", emptyIterator.toString());
    }
}
