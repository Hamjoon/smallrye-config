package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_4_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // Create a mock Property array (the concrete type is ConfigMappingInterface.Property)
        ConfigMappingInterface.Property mockProp1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property mockProp2 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] expected = new ConfigMappingInterface.Property[] { mockProp1, mockProp2 };

        // Create a spy that calls real methods (so getProperties() will execute the actual code)
        ConfigMappingInterface cmi = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to inject the mock property array into the private 'properties' field
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        propertiesField.set(cmi, expected);

        // Invoke the method under test
        ConfigMappingInterface.Property[] actual = cmi.getProperties();

        // Verify that the returned array is the same instance we injected
        assertSame("getProperties() should return the exact array stored in the field", expected, actual);
        // Additionally, verify the content of the array
        assertArrayEquals("The content of the returned array should match the injected values", expected, actual);
    }
}
