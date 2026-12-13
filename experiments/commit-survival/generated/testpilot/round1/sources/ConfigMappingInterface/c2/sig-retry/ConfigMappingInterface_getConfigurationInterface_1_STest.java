package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#getConfigurationInterface(Class)}.
 */
public class ConfigMappingInterface_getConfigurationInterface_1_STest {

    // A simple configuration mapping interface used for the test
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        // no methods needed for this test
    }

    // A regular class (not an interface) to provoke an error
    static class NotAnInterface {
    }

    @Test
    public void testGetConfigurationInterface() {
        // -----------------------------------------------------------------
        // 1. Normal usage – an interface annotated with @ConfigMapping
        // -----------------------------------------------------------------
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("The returned ConfigMappingInterface must not be null", cmi);
        assertTrue("The returned object must be an instance of ConfigMappingInterface",
                cmi instanceof ConfigMappingInterface);

        // Verify that repeated calls return the same ConfigMappingInterface instance
        ConfigMappingInterface cmiAgain = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertSame("Repeated calls should return the same ConfigMappingInterface instance", cmi, cmiAgain);

        // -----------------------------------------------------------------
        // 2. Illegal usage – passing a non‑interface type should fail
        // -----------------------------------------------------------------
        try {
            ConfigMappingInterface.getConfigurationInterface(NotAnInterface.class);
            fail("Expected IllegalArgumentException when a non‑interface class is supplied");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }

        // -----------------------------------------------------------------
        // 3. Illegal usage – passing null should fail
        // -----------------------------------------------------------------
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected NullPointerException when null is supplied");
        } catch (NullPointerException expected) {
            // expected path – nothing to do
        }
    }
}
