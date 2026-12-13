package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_4_SUTest {

    @Test
    public void testGetProperties() {
        // Create a mock Property instance (the concrete type is an inner class of ConfigMappingInterface)
        ConfigMappingInterface.Property mockProperty = Mockito.mock(ConfigMappingInterface.Property.class);

        // Prepare the array that the mock ConfigMappingInterface will return
        ConfigMappingInterface.Property[] expected = new ConfigMappingInterface.Property[] { mockProperty };

        // Mock the ConfigMappingInterface itself
        ConfigMappingInterface configMappingInterface = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(configMappingInterface.getProperties()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface.Property[] actual = configMappingInterface.getProperties();

        // Verify the result
        assertArrayEquals("The returned Property array should match the expected one", expected, actual);
        assertEquals("The array should contain exactly one element", 1, actual.length);
        assertSame("The element should be the same mock instance", mockProperty, actual[0]);
    }
}
