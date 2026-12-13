package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_20_SUTest {

    @Test
    public void testToString() {
        // The original name we will feed to the iterator
        String original = "my.prop.name";

        // Create the iterator – the constructor takes the full name string
        NameIterator iterator = new NameIterator(original);

        // The iterator's toString() should initially return the original name
        assertEquals("toString() should return the original name before iteration",
                original, iterator.toString());

        // Advance a couple of elements (if any) and verify that toString() is unchanged
        if (iterator.hasNext()) {
            iterator.next(); // first segment
        }
        if (iterator.hasNext()) {
            iterator.next(); // second segment
        }
        assertEquals("toString() should still return the original name after partial iteration",
                original, iterator.toString());

        // Exhaust the iterator completely
        while (iterator.hasNext()) {
            iterator.next();
        }

        // Even after full consumption, toString() must still reflect the original name
        assertEquals("toString() should remain the original name after full iteration",
                original, iterator.toString());
    }
}
