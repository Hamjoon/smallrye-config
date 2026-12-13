package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getConfigurationClass_1_STest {

    @ConfigMapping(prefix = "my")
    interface ValidConfig {
        // no methods needed for this test
    }

    interface NoAnnotationConfig {
        // deliberately not annotated
    }

    static class InvalidClass {
        // not an interface
    }

    @Test
    public void testGetConfigurationClass() {
        // ----- happy path: a properly annotated interface -----
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertNotNull("ConfigMappingClass should not be null for a valid config mapping", cfg);
        assertEquals("Returned ConfigMappingClass should reference the original interface",
                ValidConfig.class, cfg.getInterfaceClass());

        // ----- error path: interface without @ConfigMapping annotation -----
        try {
            ConfigMappingClass.getConfigurationClass(NoAnnotationConfig.class);
            fail("Expected IllegalArgumentException for interface without @ConfigMapping");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ----- error path: class that is not an interface -----
        try {
            ConfigMappingClass.getConfigurationClass(InvalidClass.class);
            fail("Expected IllegalArgumentException for non‑interface class");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
