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
public class ConfigMappingInterface_getProperties_4_SBUTest {

    @Test
    public void testGetProperties() {
        // Create mock Property instances
        ConfigMappingInterface.Property prop1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property prop2 = Mockito.mock(ConfigMappingInterface.Property.class);

        // Expected array to be returned by the mock ConfigMappingInterface
        ConfigMappingInterface.Property[] expected = new ConfigMappingInterface.Property[] { prop1, prop2 };

        // Mock the ConfigMappingInterface and stub getProperties()
        ConfigMappingInterface configMappingInterface = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(configMappingInterface.getProperties()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface.Property[] actual = configMappingInterface.getProperties();

        // Verify the returned array matches the expected one
        assertThat(actual, Matchers.arrayContaining(expected));

        // Verify that getProperties() was called exactly once
        Mockito.verify(configMappingInterface, Mockito.times(1)).getProperties();
    }
}
