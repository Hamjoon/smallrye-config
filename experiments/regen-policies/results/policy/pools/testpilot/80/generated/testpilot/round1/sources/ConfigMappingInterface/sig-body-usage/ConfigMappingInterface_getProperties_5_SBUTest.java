package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Array;
import java.lang.reflect.Field;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties()}.
 * The test creates a minimal concrete instance of {@code ConfigMappingInterface},
 * injects an empty {@code Property[]} array via reflection and verifies that the
 * method returns a non‑null, empty array without throwing any exception.
 */
public class ConfigMappingInterface_getProperties_5_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // Create an anonymous concrete subclass of the (abstract) ConfigMappingInterface.
        ConfigMappingInterface configMapping = new ConfigMappingInterface() {
            // No additional behaviour – we rely on the default implementation.
        };

        // The implementation stores its property definitions in a field named "properties".
        // Initialise that field to an empty Property[] array using reflection.
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        Object emptyArray = Array.newInstance(ConfigMappingInterface.Property.class, 0);
        propertiesField.set(configMapping, emptyArray);

        // Invoke the method under test.
        ConfigMappingInterface.Property[] result = configMapping.getProperties();

        // Verify the contract: the result must be non‑null and contain no elements.
        assertNotNull("The returned Property array must not be null", result);
        assertEquals("The returned Property array must be empty", 0, result.length);
    }
}
