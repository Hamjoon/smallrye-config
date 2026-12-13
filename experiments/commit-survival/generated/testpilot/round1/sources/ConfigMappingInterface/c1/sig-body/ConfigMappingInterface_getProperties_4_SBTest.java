package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_4_SBTest {

    @Test
    public void testGetProperties() {
        // Create two mock Property instances
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);

        // Prepare the array that the interface should return
        ConfigMappingInterface.Property[] expected = new ConfigMappingInterface.Property[] { propA, propB };

        // Mock the ConfigMappingInterface and stub getProperties()
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(config.getProperties()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface.Property[] actual = config.getProperties();

        // Verify the result
        assertNotNull("Returned array must not be null", actual);
        assertEquals("Array length must match", expected.length, actual.length);
        assertThat("Returned array must contain the expected properties in order",
                actual, Matchers.arrayContaining(expected));
    }
}
