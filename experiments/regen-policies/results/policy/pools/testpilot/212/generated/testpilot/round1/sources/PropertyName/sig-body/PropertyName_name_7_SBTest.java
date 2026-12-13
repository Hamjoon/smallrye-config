package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyName#name(String)}.
 */
public class PropertyName_name_7_SBTest {

    @Test
    public void testName() throws Exception {
        // Arrange
        final String expected = "my.test.property";

        // Act
        PropertyName result = PropertyName.name(expected);

        // Assert – the returned instance must not be null
        assertNotNull("PropertyName.name should not return null", result);

        // Assert – the internal 'name' field must contain the supplied value.
        // PropertyName is a simple holder; we use reflection to verify the state.
        Field nameField = result.getClass().getDeclaredField("name");
        nameField.setAccessible(true);
        Object actual = nameField.get(result);
        assertEquals("The internal name field should match the supplied argument", expected, actual);
    }
}
