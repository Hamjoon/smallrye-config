package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NameIterator#getPosition()}.
 */
public class NameIterator_getPosition_3_SBDTest {

    @Test
    public void testGetPosition() {
        // The name we will iterate over
        final String name = "a.b.c";

        // Create the iterator – at construction the cursor is before the first character
        NameIterator iterator = new NameIterator(name);

        // 1. Initial position must be -1 (cursor at the very beginning)
        assertEquals("Initial position should be -1", -1, iterator.getPosition());

        // 2. After the first call to next() the position must be >= 0 and < name.length()
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                         // advance to the first token
        String first = iterator.getToken();      // retrieve the token
        assertEquals("First token should be \"a\"", "a", first);
        int posAfterFirst = iterator.getPosition();
        assertThat("Position after first token should be within the string bounds",
                posAfterFirst, Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(0),
                        Matchers.lessThan(name.length())));

        // 3. Walk through the rest of the tokens
        while (iterator.hasNext()) {
            iterator.next();
        }

        // 4. After the iterator has consumed the whole string the position must be name.length()
        assertEquals("Position after consuming the whole name should be name.length()",
                name.length(), iterator.getPosition());
    }
}
