package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructGroup_2_STest {

    // Simple mapping interface – all properties are present in the supplied config
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        // default value is provided, but we also supply a value in the config to verify overriding
        @io.smallrye.config.WithDefault("42")
        int count();
    }

    // Mapping interface that is missing a required property (no @WithDefault)
    @ConfigMapping(prefix = "missing")
    public interface MissingConfig {
        String required(); // no default, must be present
    }

    @Test
    public void testConstructGroup() {
        // --------------------------------------------------------------------
        // 1. Successful construction of a mapping group with all required values
        // --------------------------------------------------------------------
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "test-name");
        values.put("my.count", "7");

        Config config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(values, "test"))
                .build();

        ConfigMappingContext context = ConfigMappingContext.builder()
                .config(config)
                .build();

        MyConfig myConfig = context.constructGroup(MyConfig.class);
        assertNotNull("Constructed group must not be null", myConfig);
        assertEquals("test-name", myConfig.name());
        assertEquals(7, myConfig.count());

        // --------------------------------------------------------------------
        // 2. Construction that should fail because a required property is missing
        // --------------------------------------------------------------------
        Config emptyConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(new HashMap<>(), "empty"))
                .build();

        ConfigMappingContext emptyContext = ConfigMappingContext.builder()
                .config(emptyConfig)
                .build();

        try {
            emptyContext.constructGroup(MissingConfig.class);
            fail("Expected ConfigValidationException because required property is missing");
        } catch (ConfigValidationException e) {
            // The exception should contain at least one problem describing the missing key
            assertFalse("Problems list must not be empty", e.getProblems().isEmpty());
            boolean found = e.getProblems().stream()
                    .anyMatch(p -> p.getMessage().contains("missing.required"));
            assertTrue("Exception should mention the missing property 'missing.required'", found);
        }
    }
}
