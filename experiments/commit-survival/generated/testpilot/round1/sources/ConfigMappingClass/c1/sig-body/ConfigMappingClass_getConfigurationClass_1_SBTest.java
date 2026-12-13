package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getConfigurationClass_1_SBTest {

    @Test
    public void testGetConfigurationClass() {
        // Valid class argument – should return a non‑null ConfigMappingClass instance
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConfigMappingClass.class);
        assertNotNull("Result should not be null for a valid class argument", result);
        assertTrue("Result should be an instance of ConfigMappingClass", result instanceof ConfigMappingClass);

        // Null argument – should throw IllegalArgumentException (as performed by Assert.checkNotNullParam)
        try {
            ConfigMappingClass.getConfigurationClass(null);
            fail("Expected IllegalArgumentException when classType is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
