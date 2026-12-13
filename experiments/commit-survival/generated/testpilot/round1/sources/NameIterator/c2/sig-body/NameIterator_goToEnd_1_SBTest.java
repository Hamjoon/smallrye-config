package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NameIterator_goToEnd_1_SBTest {

    @Test
    public void testGoToEnd() throws Exception {
        // Arrange: create a NameIterator with a known name
        String name = "my.test.config";
        NameIterator iterator = new NameIterator(name);

        // Use reflection to read the private 'pos' field before calling goToEnd()
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int initialPos = (int) posField.get(iterator);
        assertEquals("Initial position should be 0", 0, initialPos);

        // Act: move the iterator to the end
        iterator.goToEnd();

        // Assert: the internal position should now equal the length of the name
        int finalPos = (int) posField.get(iterator);
        assertEquals("Position after goToEnd() should be the name length",
                name.length(), finalPos);

        // Additionally, the public API should reflect that we are at the end
        assertFalse("hasNext() must be false after goToEnd()", iterator.hasNext());
    }
}
