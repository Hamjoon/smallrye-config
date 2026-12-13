package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import io.smallrye.config.ConfigMapping;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 */
public class ConfigMappingLoader_getConfigMapping_2_SBTest {

    // ----------------------------------------------------------------------
    // Test interfaces
    // ----------------------------------------------------------------------
    // Not annotated – should cause an IllegalArgumentException
    interface NotAnnotated {
        String dummy();
    }

    // Properly annotated – should be loaded successfully
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    // ----------------------------------------------------------------------
    // Test method
    // ----------------------------------------------------------------------
    @Test
    public void testGetConfigMapping() {
        // --------------------------------------------------------------
        // 1. Verify that a non‑annotated interface triggers the expected
        //    exception with a message that mentions the missing annotation.
        // --------------------------------------------------------------
        try {
            ConfigMappingLoader.getConfigMapping(NotAnnotated.class);
            fail("Expected IllegalArgumentException for non‑annotated interface");
        } catch (IllegalArgumentException e) {
            // The exact wording is defined in ConfigMessages; we only assert that
            // the message contains a hint about the missing @ConfigMapping annotation.
            assertThat(e.getMessage(),
                    Matchers.containsString("@ConfigMapping"));
        }

        // --------------------------------------------------------------
        // 2. Verify that a correctly annotated interface is loaded and
        //    returns a non‑null proxy that implements the requested type.
        // --------------------------------------------------------------
        ConfigMapping mapping = ConfigMappingLoader.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping should not be null for a valid @ConfigMapping interface", mapping);
        assertTrue("Returned object should implement the requested interface",
                mapping instanceof MyConfig);

        // Optional: obtain a strongly‑typed reference
        MyConfig config = (MyConfig) mapping;
        assertNotNull("Typed config reference should also be non‑null", config);
    }
}
