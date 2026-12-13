package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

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
                .withSources(
                        // In‑memory source with the needed keys
                        new io.smallrye.config.source.MapConfigSource(
                                java.util.Collections.singletonMap("my.name", "John"),
                                "test-source",
                                100)
                )
                .addDefaultValueSources()
                .addDiscoveredConverters()
                .addDiscoveredSources()
                .addDiscoveredInterceptors();

        // Add the second property (age) – we need a mutable map for both entries
        java.util.Map<String, String> props = new java.util.HashMap<>();
        props.put("my.name", "John");
        props.put("my.age", "30");
        builder.withSources(new io.smallrye.config.source.MapConfigSource(props, "test-source", 100));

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
