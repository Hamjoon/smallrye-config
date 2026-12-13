package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_33_STest {

    @Test
    public void testWithDefaultValues() {
        // Prepare a map of default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("test.key1", "value1");
        defaults.put("test.key2", "42");

        // Build a config using the default values
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults)
                .build();

        // Verify that the defaults are present and correctly typed
        assertEquals("value1", config.getValue("test.key1", String.class));
        assertEquals(Integer.valueOf(42), config.getValue("test.key2", Integer.class));

        // Verify that a non‑existent key is not present
        assertFalse(config.getOptionalValue("non.existent", String.class).isPresent());
    }
}
