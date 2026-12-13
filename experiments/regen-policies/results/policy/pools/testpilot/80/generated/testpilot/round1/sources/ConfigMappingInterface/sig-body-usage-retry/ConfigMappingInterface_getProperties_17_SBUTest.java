package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 *
 * <p>This test creates a minimal {@code ConfigMappingInterface} instance that represents a
 * configuration mapping with no declared properties. The expected result is an empty property
 * map for the supplied mapping class.</p>
 */
public class ConfigMappingInterface_getProperties_17_SBUTest {

    /**
     * A dummy configuration‑mapping interface. It is annotated with {@link ConfigMapping}
     * so that {@link ConfigMappingInterface} can determine the naming strategy.
     * No methods (properties) are declared, therefore the resulting property map must be empty.
     */
    @ConfigMapping(prefix = "dummy", namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE)
    interface DummyMapping {
        // no configuration properties
    }

    @Test
    public void testGetProperties() {
        // ------------------------------------------------------------
        // Arrange – create a ConfigMappingInterface instance that wraps the dummy mapping
        // ------------------------------------------------------------
        ConfigMappingInterface dummy = new ConfigMappingInterface(
                DummyMapping.class,                     // the mapping interface class
                new ConfigMappingInterface[0],         // no parent mappings
                new ConfigMappingInterface.Property[0]  // no declared properties
        );

        // ------------------------------------------------------------
        // Act – invoke the static utility method under test
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappingInterface.getProperties(dummy);

        // ------------------------------------------------------------
        // Assert – the result map must be non‑null and contain an entry for the dummy class
        // ------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the DummyMapping class as a key",
                result.containsKey(DummyMapping.class));

        // The inner map for the dummy class should be present but empty (no properties defined)
        Map<String, Map<String, ConfigMappingInterface.Property>> rootMap = result.get(DummyMapping.class);
        assertNotNull("Root map for DummyMapping must not be null", rootMap);
        assertTrue("Root map should be empty because DummyMapping defines no properties", rootMap.isEmpty());
    }
}
