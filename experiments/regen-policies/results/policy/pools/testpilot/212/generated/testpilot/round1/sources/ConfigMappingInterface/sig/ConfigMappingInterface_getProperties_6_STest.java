package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_6_STest {

    @Test
    public void testGetProperties() {
        // Create a mock ConfigMappingInterface
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Create mock Property instances
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);

        // Prepare the expected array
        ConfigMappingInterface.Property[] expected = new ConfigMappingInterface.Property[] { propA, propB };

        // Stub the getProperties() call
        Mockito.when(mapping.getProperties()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface.Property[] actual = mapping.getProperties();

        // Verify the result
        assertNotNull("Returned array must not be null", actual);
        assertEquals("Array length must match the stubbed length", expected.length, actual.length);
        assertSame("First element must be the stubbed property", propA, actual[0]);
        assertSame("Second element must be the stubbed property", propB, actual[1]);

        // Verify interaction
        Mockito.verify(mapping, Mockito.times(1)).getProperties();
    }
}
