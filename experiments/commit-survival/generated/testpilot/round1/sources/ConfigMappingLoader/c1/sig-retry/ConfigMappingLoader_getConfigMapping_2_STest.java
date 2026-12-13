package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapPropertySource;   // corrected import
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMapping_2_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("default-name")
        String name();

        int count();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a map with the configuration properties
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "test-name");
        values.put("my.count", "42");

        // Build a SmallRye Config instance backed by the map
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(new MapPropertySource("test-source", values));
        org.eclipse.microprofile.config.Config config = builder.build();

        // Register the config so that ConfigMappingLoader can find it
        ConfigProviderResolver resolver = ConfigProviderResolver.instance();
        resolver.registerConfig(config, Thread.currentThread().getContextClassLoader());

        // Load the mapping
        MyConfig mapping = ConfigMappingLoader.getConfigMapping(MyConfig.class);

        // Verify the mapping instance and its values
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("test-name", mapping.name());
        assertEquals(42, mapping.count());

        // Clean up registration (optional but good practice)
        resolver.releaseConfig(config);
    }
}
