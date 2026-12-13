package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingContextBuilder;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContext_constructGroup_2_STest {

    // Simple configuration mapping used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int port();
    }

    @Test
    public void testConstructGroup() {
        // Set the required configuration properties
        System.setProperty("my.name", "test-name");
        System.setProperty("my.port", "8080");

        try {
            // Build a ConfigMappingContext that knows about MyConfig
            ConfigMappingContext ctx = ConfigMappingContextBuilder.builder()
                    .addMapping(MyConfig.class)
                    .build();

            // Construct the group (the mapped configuration interface)
            MyConfig cfg = ctx.constructGroup(MyConfig.class);

            // Verify that the values are correctly injected
            assertThat(cfg, notNullValue());
            assertThat(cfg.name(), equalTo("test-name"));
            assertThat(cfg.port(), equalTo(8080));

        } catch (ConfigValidationException e) {
            // If validation fails the test should fail
            fail("Config validation failed: " + e.getMessage());
        } finally {
            // Clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("my.name");
            System.clearProperty("my.port");
        }
    }
}
