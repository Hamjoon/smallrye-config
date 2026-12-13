package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getMappings()}.
 */
public class SmallRyeConfig_getMappings_34_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetMappings() {
        // Set up system properties that will be used by the mapping
        System.setProperty("my.name", "test");
        System.setProperty("my.count", "5");

        try {
            // Build a SmallRyeConfig that knows about the MyConfig mapping
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addMapping(MyConfig.class)          // register the mapping
                    .addDefaultSources()                 // include system properties source
                    .build();

            // Retrieve the mappings map
            Map<Class<?>, Map<String, Object>> mappings = config.getMappings();

            // The outer map must contain an entry for MyConfig.class
            assertThat(mappings, Matchers.hasKey(MyConfig.class));

            // The inner map must contain the resolved values
            Map<String, Object> inner = mappings.get(MyConfig.class);
            assertNotNull("Inner mapping for MyConfig should not be null", inner);
            assertEquals("test", inner.get("name"));
            // The value for count is stored as an Integer after conversion
            assertEquals(5, ((Number) inner.get("count")).intValue());
        } finally {
            // Clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("my.name");
            System.clearProperty("my.count");
        }
    }
}
