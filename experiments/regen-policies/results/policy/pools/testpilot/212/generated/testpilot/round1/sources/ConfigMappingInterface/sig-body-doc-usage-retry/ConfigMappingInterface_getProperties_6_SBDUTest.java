package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_6_SBDUTest {

    @Test
    public void testGetProperties() throws Exception {
        // Mock two Property instances – we only need identity comparison.
        ConfigMappingInterface.Property prop1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property prop2 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] injected = new ConfigMappingInterface.Property[] { prop1, prop2 };

        // ConfigMappingInterface does not have a public no‑arg constructor.
        // Use reflection to invoke the package‑private constructor:
        //   ConfigMappingInterface(Class<?> type, ConfigMappingInterface[] superInterfaces, Property[] properties)
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);

        // Pass dummy values for the first two parameters – they are not used by getProperties().
        ConfigMappingInterface mapping = ctor.newInstance(null, new ConfigMappingInterface[0], injected);

        // Verify that the field really holds the injected array (optional sanity check).
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        assertSame("Reflection sanity check – field should contain the injected array",
                injected, propertiesField.get(mapping));

        // Call the method under test.
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // Verify that the returned array is exactly the one we injected.
        assertArrayEquals(
                "The getProperties() method should return the injected Property array",
                injected,
                result);
    }
}
