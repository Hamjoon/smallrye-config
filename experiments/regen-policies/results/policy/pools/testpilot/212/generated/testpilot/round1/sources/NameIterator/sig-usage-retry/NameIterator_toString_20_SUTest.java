package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_20_SUTest {

    @Test
    public void testToStringReflectsOriginalName() {
        // The original name we will feed to the iterator
        String original = "my.prop.name";

        // Create the iterator – the constructor takes the full name string
        NameIterator iterator = new NameIterator(original);

        // The iterator's toString() should contain the original name (the exact format may include a marker)
        assertTrue("toString() should contain the original name before iteration",
                iterator.toString().contains(original));

        // Advance a couple of elements (if any) and verify that toString() still contains the original name
        if (iterator.hasNext()) {
            iterator.next(); // first segment
        }
        if (iterator.hasNext()) {
            iterator.next(); // second segment
        }
        assertTrue("toString() should still contain the original name after partial iteration",
                iterator.toString().contains(original));

        // Exhaust the iterator completely
        while (iterator.hasNext()) {
            iterator.next();
        }

        // Even after full consumption, toString() must still contain the original name
        assertTrue("toString() should still contain the original name after full iteration",
                iterator.toString().contains(original));
    }
}
