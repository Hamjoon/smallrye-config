package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.Property;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getProperties_19_SDTest {

    // A simple dummy mapping class with no configuration methods.
    private static class DummyMapping {
    }

    @Test
    public void testGetProperties() {
        // Create a mock ConfigMappingInterface that represents the DummyMapping class.
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getMappingClass()).thenReturn(DummyMapping.class);
        // Use any naming strategy – it does not affect the result for an empty mapping.
        Mockito.when(mockMapping.getNamingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Invoke the method under test.
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(mockMapping);

        // Basic sanity checks.
        assertNotNull("Result map must not be null", result);
        // The map must contain an entry for the DummyMapping class.
        assertTrue("Result must contain the DummyMapping class as a key", result.containsKey(DummyMapping.class));

        // The inner map for the DummyMapping class should be present.
        Map<String, Map<String, Property>> classMap = result.get(DummyMapping.class);
        assertNotNull("Inner map for DummyMapping must not be null", classMap);
        // Because DummyMapping has no configuration methods, the inner map should be empty.
        assertTrue("Inner map for DummyMapping should be empty", classMap.isEmpty());
    }
}
