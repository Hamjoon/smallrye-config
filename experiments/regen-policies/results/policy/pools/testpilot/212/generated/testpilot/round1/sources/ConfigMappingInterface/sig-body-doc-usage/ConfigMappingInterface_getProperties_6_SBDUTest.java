package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_6_SBDUTest {

    @Test
    public void testGetProperties() throws Exception {
        // Create a concrete (anonymous) instance of ConfigMappingInterface.
        ConfigMappingInterface mapping = new ConfigMappingInterface() {
            // No additional behaviour – we will inject the properties via reflection.
        };

        // Mock two Property instances – we only need identity comparison.
        ConfigMappingInterface.Property prop1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property prop2 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] injected = new ConfigMappingInterface.Property[] { prop1, prop2 };

        // The generated ConfigMappingInterface class holds a field named "properties".
        // Use reflection to set this field to the mocked array.
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        propertiesField.set(mapping, injected);

        // Call the method under test.
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // Verify that the returned array is exactly the one we injected.
        assertArrayEquals("The getProperties() method should return the injected Property array",
                injected, result);
    }
}
