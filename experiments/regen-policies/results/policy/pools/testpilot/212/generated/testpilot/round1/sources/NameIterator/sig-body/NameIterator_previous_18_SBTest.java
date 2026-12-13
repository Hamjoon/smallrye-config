package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NameIterator#previous()}.
 */
public class NameIterator_previous_18_SBTest {

    @Test
    public void testPrevious() throws Exception {
        // The name consists of three segments: "foo", "bar", "baz"
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // The iterator starts positioned after the last character (pos == length)
        // Calling previous() should move the internal position to the dot that
        // separates the last two segments ("bar" and "baz").
        iterator.previous();

        // Use reflection to read the private 'pos' field that previous() manipulates.
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int actualPos = (int) posField.get(iterator);

        // Expected position:
        // "foo.bar.baz"
        //  01234567890
        // The dot before "baz" is at index 7, so after previous()
        // the iterator's pos should be 7 (dot index).
        int expectedPos = 7;

        assertEquals("The iterator's position after calling previous() is incorrect.", expectedPos, actualPos);
    }
}
