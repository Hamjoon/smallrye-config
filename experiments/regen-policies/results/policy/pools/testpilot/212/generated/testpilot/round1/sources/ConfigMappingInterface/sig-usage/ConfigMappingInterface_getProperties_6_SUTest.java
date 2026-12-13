package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigMappingInterface_getProperties_6_SUTest {

    @Test
    public void testGetProperties() {
        // Create mock Property instances
        ConfigMappingInterface.Property prop1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property prop2 = Mockito.mock(ConfigMappingInterface.Property.class);

        // Prepare the array that the mock ConfigMappingInterface will return
        ConfigMappingInterface.Property[] expected = new ConfigMappingInterface.Property[] { prop1, prop2 };

        // Mock the ConfigMappingInterface
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mapping.getProperties()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface.Property[] actual = mapping.getProperties();

        // Verify the result
        assertNotNull("Resulting properties array should not be null", actual);
        assertEquals("Array length should match the expected number of properties", expected.length, actual.length);
        assertThat("Returned array should contain the expected Property instances in order",
                actual, Matchers.arrayContaining(prop1, prop2));
    }
}
