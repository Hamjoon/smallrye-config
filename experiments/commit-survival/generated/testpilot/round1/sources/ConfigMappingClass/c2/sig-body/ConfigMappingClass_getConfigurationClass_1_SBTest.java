package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getConfigurationClass_1_SBTest {

    // A simple dummy class to use as a key for the configuration mapping cache.
    private static class Dummy {}

    @Test
    public void testGetConfigurationClass() {
        // First call should create (or retrieve) a ConfigMappingClass instance for Dummy.
        ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(Dummy.class);
        assertNotNull("The returned ConfigMappingClass should not be null", first);

        // A second call with the same class should return the same cached instance.
        ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(Dummy.class);
        assertSame("Subsequent calls should return the same ConfigMappingClass instance", first, second);

        // Passing a null argument must result in an exception (the exact type depends on the internal check).
        try {
            ConfigMappingClass.getConfigurationClass(null);
            fail("Expected an exception when classType is null");
        } catch (RuntimeException e) {
            // The implementation uses Assert.checkNotNullParam which throws IllegalArgumentException.
            // Accept any RuntimeException that indicates a null argument.
            assertTrue("Exception should indicate a null argument",
                    e.getMessage().toLowerCase().contains("null"));
        }
    }
}
