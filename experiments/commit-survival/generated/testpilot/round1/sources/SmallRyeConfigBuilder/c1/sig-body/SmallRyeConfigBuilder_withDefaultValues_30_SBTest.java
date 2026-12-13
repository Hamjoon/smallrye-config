package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_30_SBTest {

    @Test
    public void testWithDefaultValues() {
        // Prepare a map with default configuration values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("test.int", "42");
        defaults.put("test.bool", "true");
        defaults.put("test.string", "hello");

        // Create a builder and inject the defaults
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that the defaults are visible through the config API
        assertEquals(Integer.valueOf(42), config.getValue("test.int", Integer.class));
        assertEquals(Boolean.TRUE, config.getValue("test.bool", Boolean.class));
        assertEquals("hello", config.getValue("test.string", String.class));

        // Verify that the internal map of the builder actually contains the entries
        // (this is a white‑box check, but useful for the purpose of the test)
        assertTrue(builder.getDefaultValues().containsKey("test.int"));
        assertTrue(builder.getDefaultValues().containsKey("test.bool"));
        assertTrue(builder.getDefaultValues().containsKey("test.string"));
    }
}
