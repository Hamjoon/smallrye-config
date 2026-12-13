package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SBDTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigurationInterface() {
        // First call should return a non‑null ConfigMappingInterface for a proper @ConfigMapping interface
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should be returned for a @ConfigMapping interface", first);

        // Subsequent call with the same class should return the same cached instance
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertSame("Subsequent calls should return the cached ConfigMappingInterface instance", first, second);

        // Passing a class that is not a @ConfigMapping interface should yield null
        ConfigMappingInterface notConfig = ConfigMappingInterface.getConfigurationInterface(String.class);
        assertNull("Non‑config interface should return null", notConfig);
    }
}
