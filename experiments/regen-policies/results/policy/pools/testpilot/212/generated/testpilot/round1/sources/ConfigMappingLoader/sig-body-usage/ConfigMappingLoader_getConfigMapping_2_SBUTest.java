package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMapping_2_SBUTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigMapping() {
        // Load the configuration mapping for the MyConfig interface
        Object mapping = ConfigMappingLoader.getConfigMapping(MyConfig.class);

        // The loader must return a non‑null proxy instance
        assertNotNull("ConfigMappingLoader returned null", mapping);

        // The returned object must implement the requested mapping interface
        assertTrue("Returned object does not implement MyConfig", mapping instanceof MyConfig);

        // As no configuration source is provided in the test, the property should be null
        MyConfig config = (MyConfig) mapping;
        assertNull("Expected default value to be null when no config is present", config.name());
    }
}
