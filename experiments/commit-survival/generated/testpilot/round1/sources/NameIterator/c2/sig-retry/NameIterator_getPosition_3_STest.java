package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_STest {

    @Test
    public void testGetPosition() {
        // The name contains three logical parts: "foo", "bar[0]" and "baz"
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // Before any call to next() the iterator is positioned at the start of the first token
        assertEquals(0, iterator.getPosition());

        // First token
        iterator.next();                     // advance to the first token
        String first = iterator.getCurrent(); // retrieve the token value
        assertEquals("foo", first);
        // Position should still point to the start of the token that was just returned
        assertEquals(0, iterator.getPosition());

        // Second token
        iterator.next();                     // advance to the second token
        String second = iterator.getCurrent();
        assertEquals("bar[0]", second);
        // The start index of "bar[0]" in the original string is 4 (after "foo.")
        assertEquals(4, iterator.getPosition());

        // Third token
        iterator.next();                     // advance to the third token
        String third = iterator.getCurrent();
        assertEquals("baz", third);
        // The start index of "baz" in the original string is 10 (after "foo.bar[0].")
        assertEquals(10, iterator.getPosition());

        // No more tokens should be available
        assertFalse(iterator.hasNext());
    }
}
