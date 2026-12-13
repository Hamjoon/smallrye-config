package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_build_72_STest {

    @Test
    public void testBuild() {
        // Prepare a simple map‑based config source
        Map<String, String> values = new HashMap<>();
        values.put("my.test.int", "123");
        values.put("my.test.string", "hello");

        // Build the configuration using the builder
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source", values))
                .build();

        // Verify that the builder returned a non‑null SmallRyeConfig instance
        assertNotNull("Config should not be null", config);

        // Verify that the values from the map source are correctly resolved
        assertEquals("Integer conversion failed", Integer.valueOf(123),
                config.getValue("my.test.int", Integer.class));
        assertEquals("String value mismatch", "hello",
                config.getValue("my.test.string", String.class));

        // Verify that a missing key returns null (or throws NoSuchElementException via getValue)
        // Using getOptionalValue to avoid exception
        assertFalse("Optional should be empty for unknown key",
                config.getOptionalValue("non.existent.key", String.class).isPresent());
    }
}
