package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMapping_2_SBTest {

    // A minimal valid config‑mapping interface
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        String hello();
    }

    @Test
    public void testGetConfigMapping() {
        // ----- happy path: a proper @ConfigMapping interface -----
        Object mapping = ConfigMappingLoader.getConfigMapping(TestConfig.class);
        assertNotNull("Mapping should not be null for a valid @ConfigMapping interface", mapping);
        assertTrue("Returned object should implement the requested interface",
                TestConfig.class.isInstance(mapping));

        TestConfig cfg = (TestConfig) mapping;
        // With no configuration source the value is expected to be null
        assertNull("Method should return null when no config value is present", cfg.hello());

        // ----- error path: a class that is NOT a config‑mapping interface -----
        try {
            ConfigMappingLoader.getConfigMapping(String.class);
            fail("Expected IllegalArgumentException for non‑config‑mapping class");
        } catch (IllegalArgumentException e) {
            // The message bundle method returns the formatted message directly (as a String)
            String expectedMessage = ConfigMessages.msg.invalidConfigMappingClass(String.class.getName());
            assertEquals("Exception message should match the one from ConfigMessages",
                    expectedMessage, e.getMessage());
        }
    }
}
