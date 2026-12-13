package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NameIterator#previous()}.
 *
 * The {@link NameIterator} starts positioned *before* the first segment.
 * To be able to move backwards we first iterate forward until the iterator
 * reaches the end of the name (i.e. {@code pos == name.length()}), and then
 * invoke {@code previous()}. After this call the iterator should be positioned
 * at the start of the last segment ("baz").
 */
public class NameIterator_previous_18_SBTest {

    @Test
    public void testPrevious() throws Exception {
        // The name consists of three segments: "foo", "bar", "baz"
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Move the iterator to the end of the name by iterating forward.
        while (iterator.hasNext()) {
            iterator.next();
        }

        // At this point the internal position is at the end of the string (index 11).
        // Calling previous() should move the internal position to the start of the
        // last segment ("baz"), which begins at index 8.
        iterator.previous();

        // Use reflection to read the private 'pos' field that previous() manipulates.
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int actualPos = (int) posField.get(iterator);

        // Expected position: start of "baz" (index 8)
        int expectedPos = 8;

        assertEquals("The iterator's position after calling previous() is incorrect.",
                expectedPos, actualPos);
    }
}
