package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SDTest {

    @Test
    public void testGetPosition() {
        // Prepare a sample name with several segments
        String name = "foo.bar.baz";

        // Create the iterator – the cursor should start before the first character
        NameIterator iterator = new NameIterator(name);
        assertEquals("Initial position must be -1 (cursor before the first character)",
                -1, iterator.getPosition());

        // Walk through the whole name using the iterator
        while (iterator.hasNext()) {
            iterator.next(); // advance to the next segment
        }

        // After the last element has been consumed the cursor should be at the end of the string
        assertEquals("Position after consuming the whole name must be name.length()",
                name.length(), iterator.getPosition());
    }
}
