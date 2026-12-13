package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SDTest {

    @Test
    public void testGetPosition() {
        // Create a NameIterator for a simple dotted name
        String name = "alpha.beta.gamma";
        NameIterator iterator = new NameIterator(name);

        // At the very beginning the cursor position must be -1
        assertEquals("Initial position should be -1", -1, iterator.getPosition());

        // After the first call to next() the cursor must have moved forward
        // (any value >= 0 and < name.length() is acceptable for the first token)
        assertTrue("Iterator should have a next element", iterator.hasNext());
        iterator.next();
        int posAfterFirst = iterator.getPosition();
        assertTrue("Position after first token should be >= 0", posAfterFirst >= 0);
        assertTrue("Position after first token should be < name length", posAfterFirst < name.length());

        // Iterate to the end of the name
        while (iterator.hasNext()) {
            iterator.next();
        }

        // When the iterator has consumed the whole string the cursor must be at the end
        assertEquals("Position after consuming all tokens should be name length",
                name.length(), iterator.getPosition());
    }
}
