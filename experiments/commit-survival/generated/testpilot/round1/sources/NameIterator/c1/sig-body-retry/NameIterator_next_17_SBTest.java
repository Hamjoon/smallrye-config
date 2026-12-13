package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#next()}.
 */
public class NameIterator_next_17_SBTest {

    @Test
    public void testNext() throws Exception {
        // Arrange: a simple name with a single separator
        String name = "foo.bar";
        NameIterator iterator = new NameIterator(name);

        // Use reflection to access the private 'pos' field
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Initial position must be -1 (as defined by NameIterator)
        int initialPos = (int) posField.get(iterator);
        assertEquals("Initial position should be -1", -1, initialPos);

        // Act: first call to next()
        iterator.next();

        // Assert: position should now be the index of the first separator ('.')
        int afterFirstNext = (int) posField.get(iterator);
        int expectedFirstPos = name.indexOf('.'); // 3
        assertEquals("Position after first next() should be at the first separator", expectedFirstPos, afterFirstNext);

        // Act: second call to next()
        iterator.next();

        // Assert: position should now be at the end of the string (no more separators)
        int afterSecondNext = (int) posField.get(iterator);
        int expectedSecondPos = name.length(); // 7
        assertEquals("Position after second next() should be at the end of the string", expectedSecondPos, afterSecondNext);
    }
}
