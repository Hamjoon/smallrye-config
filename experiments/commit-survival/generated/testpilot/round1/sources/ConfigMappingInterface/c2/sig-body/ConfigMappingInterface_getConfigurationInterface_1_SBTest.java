package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SBTest {

    @ConfigMapping(prefix = "sample")
    public interface SampleConfig {
        // No methods needed for this test
    }

    @Test
    public void testGetConfigurationInterface() {
        // First call – should return a non‑null ConfigMappingInterface instance
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SampleConfig.class);
        assertNotNull("The returned ConfigMappingInterface must not be null", first);

        // Second call with the same interface – should return the same cached instance
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SampleConfig.class);
        assertSame("Subsequent calls must return the same cached instance", first, second);

        // Passing a null argument must result in an exception (the implementation checks for null)
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected an exception when passing null to getConfigurationInterface");
        } catch (Exception e) {
            // The exact type depends on the internal Assert implementation; accept either IllegalArgumentException or NullPointerException
            assertTrue("Unexpected exception type: " + e.getClass(),
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
