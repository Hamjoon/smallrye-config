package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SBDTest {

    @Test
    public void testGetPosition() {
        // Create an iterator for a known string
        NameIterator iterator = new NameIterator("test");

        // 1. At construction the cursor should be before the first character
        assertEquals("Initial position should be -1", -1, iterator.getPosition());

        // 2. After moving to the first character the position must be 0
        assertTrue("Iterator should have a next element", iterator.hasNext());
        iterator.next();                                 // advance cursor
        char first = iterator.getCurrent();              // retrieve current character
        assertEquals("First character should be 't'", 't', first);
        assertEquals("Position after first next() should be 0", 0, iterator.getPosition());

        // 3. After moving to the second character the position must be 1
        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                                 // advance cursor
        char second = iterator.getCurrent();             // retrieve current character
        assertEquals("Second character should be 'e'", 'e', second);
        assertEquals("Position after second next() should be 1", 1, iterator.getPosition());

        // 4. Consume the rest of the characters
        while (iterator.hasNext()) {
            iterator.next();
        }

        // 5. When the iterator is at the end, the position should equal the length of the string
        assertEquals("Position at the end should be the length of the string (4)", 4, iterator.getPosition());
    }
}
