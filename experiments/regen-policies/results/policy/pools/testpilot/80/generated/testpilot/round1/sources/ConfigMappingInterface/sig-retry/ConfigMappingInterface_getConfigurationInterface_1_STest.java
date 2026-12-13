package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getConfigurationInterface(Class)}.
 */
public class ConfigMappingInterface_getConfigurationInterface_1_STest {

    // A valid configuration mapping interface – must be annotated with @ConfigMapping
    @ConfigMapping(prefix = "my")
    interface ValidConfig {
        // No methods needed for this test
    }

    // A class that is NOT annotated with @ConfigMapping
    interface NotAnnotated {
    }

    @Test
    public void testGetConfigurationInterface() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful lookup for a properly annotated interface
        // --------------------------------------------------------------------
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ValidConfig.class);
        assertNotNull("The returned ConfigMappingInterface must not be null", cmi);

        // Use reflection to avoid compile‑time coupling to the exact API of ConfigMappingInterface
        // The actual method name in the current SmallRye Config version is "getInterface"
        Class<?> returnedInterface = (Class<?>) cmi.getClass()
                .getMethod("getInterface")
                .invoke(cmi);
        assertEquals("The ConfigMappingInterface should expose the original interface class",
                ValidConfig.class, returnedInterface);

        // --------------------------------------------------------------------
        // 2. Failure when the supplied type is not annotated with @ConfigMapping
        // --------------------------------------------------------------------
        try {
            ConfigMappingInterface.getConfigurationInterface(NotAnnotated.class);
            fail("Expected IllegalArgumentException because the type is not annotated with @ConfigMapping");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages; we only assert that it mentions the annotation
            assertThat(e.getMessage(),
                    Matchers.containsString("@ConfigMapping"));
        }
    }
}
