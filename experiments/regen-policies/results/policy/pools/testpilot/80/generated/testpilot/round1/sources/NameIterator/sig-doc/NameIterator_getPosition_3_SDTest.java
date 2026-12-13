package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SDTest {

    @Test
    public void testGetPosition() {
        // Arrange: a simple dotted name
        String name = "a.b.c";
        NameIterator iterator = new NameIterator(name);

        // At the very beginning the cursor should be -1
        assertEquals("Initial position should be -1", -1, iterator.getPosition());

        // Consume all tokens
        while (iterator.hasNext()) {
            iterator.next();
        }

        // After the last token the cursor should be at the end of the string
        assertEquals("Final position should be the length of the name",
                name.length(), iterator.getPosition());
    }
}
