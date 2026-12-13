package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_17_SBUTest {

    /**
     * A minimal concrete subclass of {@link ConfigMappingInterface} that provides a naming strategy.
     * No configuration properties are declared, so the resulting property map should be empty.
     */
    static class DummyConfigMapping extends ConfigMappingInterface {
        @Override
        public ConfigMapping.NamingStrategy getNamingStrategy() {
            // any naming strategy works for this test – we pick KEBAB_CASE arbitrarily
            return ConfigMapping.NamingStrategy.KEBAB_CASE;
        }
    }

    @Test
    public void testGetProperties() {
        // Arrange – create an instance of the dummy mapping
        ConfigMappingInterface dummy = new DummyConfigMapping();

        // Act – invoke the static utility method under test
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappingInterface.getProperties(dummy);

        // Assert – the result map must be non‑null and contain an entry for the dummy class
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the DummyConfigMapping class as a key",
                result.containsKey(DummyConfigMapping.class));

        // The inner map for the dummy class should be present but empty (no properties defined)
        Map<String, Map<String, ConfigMappingInterface.Property>> rootMap = result.get(DummyConfigMapping.class);
        assertNotNull("Root map for DummyConfigMapping must not be null", rootMap);
        assertTrue("Root map should be empty because DummyConfigMapping defines no properties", rootMap.isEmpty());
    }
}
