package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructGroup_2_SBTest {

    // Simple config mapping interface used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int age();
    }

    @Test
    public void testConstructGroup() {
        // Build a SmallRye Config containing the properties required by the mapping
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .addDefaultValueSources()
                .addDiscoveredConverters()
                .addDiscoveredSources()
                .addDiscoveredInterceptors();

        // In‑memory source with the needed keys
        Map<String, String> props = new HashMap<>();
        props.put("my.name", "John");
        props.put("my.age", "30");
        builder.withSources(new MapConfigSource(props, "test-source", 100));

        // Build the Config instance
        Config config = builder.build();

        // Create the ConfigMappingContext with a concrete naming strategy
        ConfigMappingContext context = new ConfigMappingContext(config, NamingStrategy.KEBAB_CASE);

        // Invoke the method under test
        MyConfig mapping = context.constructGroup(MyConfig.class);

        // Verify that the returned proxy is not null and returns the expected values
        assertNotNull("Mapping object should not be null", mapping);
        assertEquals("John", mapping.name());
        assertEquals(30, mapping.age());
    }
}
