package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SDTest {

    // A simple configuration mapping interface used for the test
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        // No methods required for this test
    }

    @Test
    public void testGetConfigurationInterface() {
        // First call – should return a non‑null ConfigMappingInterface instance
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        assertNotNull("The configuration interface should be discovered for a @ConfigMapping type", first);

        // Second call – should return the same cached instance
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        assertSame("Subsequent calls must return the cached instance", first, second);

        // A class that is NOT a @ConfigMapping interface must yield null
        ConfigMappingInterface notConfig = ConfigMappingInterface.getConfigurationInterface(Runnable.class);
        assertNull("Non‑@ConfigMapping types must return null", notConfig);
    }
}
