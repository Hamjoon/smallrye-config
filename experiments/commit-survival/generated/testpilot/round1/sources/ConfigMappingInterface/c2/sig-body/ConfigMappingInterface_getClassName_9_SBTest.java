package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getClassName()}.
 */
public class ConfigMappingInterface_getClassName_9_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Create a mock that calls real methods (so the actual implementation of getClassName() is used)
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to set the private field that backs getClassName()
        // The field name is inferred from the source comment: "className"
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expected = "com.example.MyConfig";
        classNameField.set(mapping, expected);

        // Verify that the getter returns the value we injected
        String actual = mapping.getClassName();
        assertEquals("The class name returned by getClassName() should match the injected value", expected, actual);
    }
}
