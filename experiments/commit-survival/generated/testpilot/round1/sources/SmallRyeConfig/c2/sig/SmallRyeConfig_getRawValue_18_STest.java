package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class SmallRyeConfig_getRawValue_18_STest {

    @Test
    public void testGetRawValue() {
        // Prepare a simple map‑backed config source
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "rawValue");

        // Build a SmallRyeConfig that includes the map source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .addConfigSource(new MapConfigSource(data, "test-source"))
                .build();

        // The raw value for an existing key should be returned unchanged
        assertEquals("rawValue", config.getRawValue("my.prop"));

        // For a non‑existent key the method must return null
        assertNull(config.getRawValue("missing.prop"));
    }
}
