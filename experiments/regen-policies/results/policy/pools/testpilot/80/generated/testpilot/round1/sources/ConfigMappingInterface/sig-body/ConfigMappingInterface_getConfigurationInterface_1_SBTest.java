package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SBTest {

    @ConfigMapping(prefix = "test")
    interface TestConfig {
        // No methods needed for this test
    }

    @Test
    public void testGetConfigurationInterface() {
        // First retrieval – should create a ConfigMappingInterface instance
        ConfigMappingInterface cfg1 = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        assertNotNull("ConfigMappingInterface should not be null for a valid @ConfigMapping interface", cfg1);

        // Second retrieval – should return the same cached instance
        ConfigMappingInterface cfg2 = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        assertSame("Subsequent calls should return the cached ConfigMappingInterface instance", cfg1, cfg2);

        // Null argument – should fail with IllegalArgumentException (as performed by Assert.checkNotNullParam)
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected IllegalArgumentException when passing null to getConfigurationInterface");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
