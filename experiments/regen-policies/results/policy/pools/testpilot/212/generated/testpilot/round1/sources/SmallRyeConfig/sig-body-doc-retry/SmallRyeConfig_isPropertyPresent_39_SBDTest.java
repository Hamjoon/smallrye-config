package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_39_SBDTest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a map‑based config source with three entries:
        // 1. a normal property with a non‑empty value,
        // 2. a property whose value is the empty string,
        // 3. (no entry for a missing property – it will be absent).
        Map<String, String> data = new HashMap<>();
        data.put("app.name", "smallrye");
        data.put("app.empty", ""); // empty value should be treated as not present

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MapConfigSource(data, "test-source"))
                .build();

        // Positive case – property exists and has a non‑empty value
        assertTrue("Property 'app.name' should be reported as present",
                config.isPropertyPresent("app.name"));

        // Empty‑string case – property exists but value is empty, should be reported as not present
        assertFalse("Property 'app.empty' should be reported as not present because its value is empty",
                config.isPropertyPresent("app.empty"));

        // Missing property – should be reported as not present
        assertFalse("Non‑existent property should be reported as not present",
                config.isPropertyPresent("app.missing"));
    }
}
