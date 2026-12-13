package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 *
 * The test defines a minimal {@code @ConfigMapping} interface and verifies that the
 * loader returns a proxy that implements the interface. Because no configuration
 * source is provided, the property method should return {@code null}.
 */
public class ConfigMappingLoader_getConfigMapping_2_SBTest {

    // Minimal configuration mapping used for the test.
    // The @ConfigItem annotation is optional – the method name is used as the property name.
    @ConfigMapping(prefix = "test")
    public interface TestConfig {
        String value();   // defaults to property "value"
    }

    @Test
    public void testGetConfigMapping() {
        // Load the configuration mapping for the TestConfig interface
        Object mapping = ConfigMappingLoader.getConfigMapping(TestConfig.class);

        // The loader must never return null
        assertNotNull("ConfigMappingLoader returned null", mapping);

        // The returned object must implement the requested interface
        assertTrue("Returned object does not implement TestConfig",
                mapping instanceof TestConfig);

        // Cast to the interface and verify the default behaviour (no config source -> null)
        TestConfig config = (TestConfig) mapping;
        assertNull("Expected property to be null when no config source is present", config.value());
    }
}
