package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SBDTest {

    @ConfigMapping
    interface TestConfig {
        // Example property method – the actual signature is irrelevant for this test
        String someProperty();
    }

    @Test
    public void testGetConfigurationInterface() {
        // 1. The method should return a non‑null ConfigMappingInterface for a proper @ConfigMapping interface
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        assertNotNull("Expected a ConfigMappingInterface for a @ConfigMapping interface", first);

        // 2. The result should be cached – a second call returns the same instance
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        assertSame("Expected the same ConfigMappingInterface instance on subsequent calls (caching)", first, second);

        // 3. For a class that is not a configuration interface, the method should return null
        ConfigMappingInterface notConfig = ConfigMappingInterface.getConfigurationInterface(java.util.List.class);
        assertNull("Expected null for a non‑configuration interface", notConfig);
    }
}
