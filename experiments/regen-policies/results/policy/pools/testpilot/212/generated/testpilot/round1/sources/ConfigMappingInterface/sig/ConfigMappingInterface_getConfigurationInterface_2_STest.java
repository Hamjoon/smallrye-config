package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getConfigurationInterface(Class)}.
 */
public class ConfigMappingInterface_getConfigurationInterface_2_STest {

    // ----------------------------------------------------------------------
    // Test fixtures
    // ----------------------------------------------------------------------
    @ConfigMapping(prefix = "valid")
    public interface ValidConfig {
        // no members needed for this test
    }

    // No @ConfigMapping annotation – should trigger an error
    public interface InvalidConfig {
        // no members needed for this test
    }

    // ----------------------------------------------------------------------
    // Tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetConfigurationInterface() {
        // ----- happy path -------------------------------------------------
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ValidConfig.class);
        assertNotNull("The ConfigMappingInterface should not be null for a properly annotated interface", cmi);
        // the returned ConfigMappingInterface must expose the original interface class
        assertEquals("The returned ConfigMappingInterface should reference the original interface",
                ValidConfig.class, cmi.getConfigurationInterface());

        // ----- error path -------------------------------------------------
        try {
            ConfigMappingInterface.getConfigurationInterface(InvalidConfig.class);
            fail("Expected IllegalArgumentException because the interface is not annotated with @ConfigMapping");
        } catch (IllegalArgumentException e) {
            // The message should contain a hint that @ConfigMapping is required.
            assertThat(e.getMessage(),
                    Matchers.containsString("@ConfigMapping"));
        }
    }
}
