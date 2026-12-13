package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Test for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_SDTest {

    // A simple configuration interface used for the test
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    @Test
    public void testGetInterfaceType() {
        // Build a ConfigMapping for the DummyConfig interface
        ConfigMapping configMapping = ConfigMappingBuilder.builder()
                .addMapping(DummyConfig.class)
                .build();

        // The resulting ConfigMapping should be an instance of ConfigMappingInterface
        assertTrue(configMapping instanceof ConfigMappingInterface);
        ConfigMappingInterface configMappingInterface = (ConfigMappingInterface) configMapping;

        // Verify that getInterfaceType() returns the expected class
        assertEquals(DummyConfig.class, configMappingInterface.getInterfaceType());
    }
}
