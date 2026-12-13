package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getConfigurationClass_1_SBTest {

    @Test
    public void testGetConfigurationClass() {
        // Verify that a valid class returns a non‑null ConfigMappingClass instance
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConfigMappingClass.class);
        assertNotNull("Result should not be null for a valid class", result);
        assertTrue("Result should be an instance of ConfigMappingClass", result instanceof ConfigMappingClass);

        // Verify that passing a null argument triggers the expected IllegalArgumentException
        try {
            ConfigMappingClass.getConfigurationClass(null);
            fail("Expected IllegalArgumentException when classType is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
