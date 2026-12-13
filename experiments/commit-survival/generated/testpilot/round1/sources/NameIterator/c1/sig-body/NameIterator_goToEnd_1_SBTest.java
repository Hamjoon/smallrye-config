package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#goToEnd()}.
 */
public class NameIterator_goToEnd_1_SBTest {

    @Test
    public void testGoToEnd() throws Exception {
        // Arrange: create an iterator with a known name
        String name = "some.test.name";
        NameIterator iterator = new NameIterator(name);

        // Access the private 'pos' field via reflection
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Verify the initial position is not already at the end
        int initialPos = (int) posField.get(iterator);
        assertTrue("Initial position should be less than the name length", initialPos < name.length());

        // Act: move the iterator to the end
        iterator.goToEnd();

        // Assert: the position should now equal the length of the name
        int finalPos = (int) posField.get(iterator);
        assertEquals("After goToEnd(), position must be set to name length",
                     name.length(), finalPos);
    }
}
