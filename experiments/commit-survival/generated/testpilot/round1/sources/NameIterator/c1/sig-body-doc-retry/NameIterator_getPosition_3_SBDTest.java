package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_SBDTest {

    @Test
    public void testGetPosition() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("foo.bar");

        // At the very beginning the cursor position must be -1
        assertEquals("Initial position should be -1", -1, iterator.getPosition());

        // After the first call to next() the iterator should have moved past "foo"
        iterator.next();
        String first = iterator.getCurrent();
        assertEquals("First token", "foo", first);
        // Position should now be the index of the dot that separates the tokens (3)
        assertEquals("Position after first token", 3, iterator.getPosition());

        // After the second call to next() the iterator should be at the end of the string
        iterator.next();
        String second = iterator.getCurrent();
        assertEquals("Second token", "bar", second);
        // Position should now be the length of the original string (7)
        assertEquals("Position after second token (end of string)", 7, iterator.getPosition());

        // No more tokens are available; the position must stay at the end
        assertFalse("Iterator should have no more elements", iterator.hasNext());
        assertEquals("Position after iteration completed", 7, iterator.getPosition());
    }
}
