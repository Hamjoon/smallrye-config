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
        // Arrange: create a NameIterator with a known name
        String name = "my.config.property";
        NameIterator iterator = new NameIterator(name);

        // Act: move the iterator to the end
        iterator.goToEnd();

        // Assert: the internal position should now equal the length of the name
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int pos = (int) posField.get(iterator);
        assertEquals("Iterator should be positioned at the end of the name", name.length(), pos);
    }
}
