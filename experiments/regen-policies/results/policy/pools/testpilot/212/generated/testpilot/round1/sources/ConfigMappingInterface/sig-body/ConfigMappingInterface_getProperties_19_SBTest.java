package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_19_SBTest {

    @Test
    public void testGetProperties() {
        // Create a mock ConfigMappingInterface
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        // Stub the naming strategy – any non‑null value is acceptable for the static method
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Invoke the static method under test
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappingInterface.getProperties(mockMapping);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        // The map should contain an entry for the mock's runtime class
        assertTrue("Result must contain the mock's class as a key",
                result.containsKey(mockMapping.getClass()));

        // The inner map for that class should be present (even if empty)
        Map<String, Map<String, ConfigMappingInterface.Property>> groupMap = result.get(mockMapping.getClass());
        assertNotNull("Inner group map must not be null", groupMap);
        // Because the mock does not declare any configuration properties, the group map should be empty
        assertTrue("Group map should be empty for a mock without properties", groupMap.isEmpty());
    }
}
