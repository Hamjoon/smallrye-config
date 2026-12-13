package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_20_STest {

    @Test
    public void testToString() {
        // The original name we will use for the iterator
        String original = "my.prop[0].value";

        // Create the iterator
        NameIterator iterator = new NameIterator(original);

        // toString should initially return the original name
        assertEquals("toString should return the original name before iteration", original, iterator.toString());

        // Iterate a few elements and verify that toString still returns the original name
        assertTrue("Iterator should have elements", iterator.hasNext());
        iterator.next();                                   // advance to the first element
        assertEquals("First element should be 'my'", "my", iterator.getCurrent());
        assertEquals("toString should still return the original name after one next()", original, iterator.toString());

        // Continue iterating to the end
        while (iterator.hasNext()) {
            iterator.next();
        }

        // After full consumption, toString must still return the original name
        assertEquals("toString should return the original name after full iteration", original, iterator.toString());
    }
}
