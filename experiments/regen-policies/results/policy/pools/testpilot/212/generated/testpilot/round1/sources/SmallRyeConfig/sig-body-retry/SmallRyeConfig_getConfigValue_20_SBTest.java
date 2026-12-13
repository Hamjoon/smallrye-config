package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigValue_20_SBTest {

    @Test
    public void testGetConfigValue() {
        // Create a simple ConfigSource that contains the key "my.key"
        Map<String, String> values = new HashMap<>();
        values.put("my.key", "myValue");
        MapConfigSource source = new MapConfigSource(values, "test-source");

        // Build a SmallRyeConfig with the source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Existing key – should return the value supplied by the ConfigSource
        ConfigValue present = config.getConfigValue("my.key");
        assertNotNull("ConfigValue for existing key must not be null", present);
        assertEquals("my.key", present.getName());
        assertEquals("myValue", present.getValue());

        // 2. Missing key – SmallRyeConfig should create an empty ConfigValue
        ConfigValue missing = config.getConfigValue("unknown.key");
        assertNotNull("ConfigValue for missing key must not be null", missing);
        assertEquals("unknown.key", missing.getName());
        assertNull("Value for missing key should be null", missing.getValue());
    }
}
