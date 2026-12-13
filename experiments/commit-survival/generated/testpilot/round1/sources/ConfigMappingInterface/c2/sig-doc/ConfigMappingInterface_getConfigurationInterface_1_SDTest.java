package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SDTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String hello();
    }

    @Test
    public void testGetConfigurationInterface() {
        // Positive case: a proper @ConfigMapping interface should yield a non‑null ConfigMappingInterface
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("Expected a ConfigMappingInterface for a valid @ConfigMapping interface", cmi);

        // Negative case: a class that is not a @ConfigMapping interface should yield null
        ConfigMappingInterface notCmi = ConfigMappingInterface.getConfigurationInterface(String.class);
        assertNull("Expected null for a type that is not a @ConfigMapping interface", notCmi);
    }
}
