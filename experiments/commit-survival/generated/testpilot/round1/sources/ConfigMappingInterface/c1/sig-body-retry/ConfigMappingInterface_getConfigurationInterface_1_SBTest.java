package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SBTest {

    // Simple config‑mapping interface used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigurationInterface() {
        // ----- happy path ----------------------------------------------------
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should not be null for a valid mapping interface", cmi);
        // Verify that the prefix defined on the mapping interface is correctly exposed
        assertEquals("Returned ConfigMappingInterface should expose the correct prefix",
                "my", cmi.getPrefix());

        // ----- null argument -------------------------------------------------
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected IllegalArgumentException when passing null to getConfigurationInterface");
        } catch (IllegalArgumentException expected) {
            // expected – the method validates its argument
        }
    }
}
