package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_30_STest {

    @Test
    public void testWithDefaultValues() {
        // Prepare a map of default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.string.prop", "defaultString");
        defaults.put("my.int.prop", "123");
        defaults.put("my.boolean.prop", "true");

        // Build a config using the default values
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults)
                .build();

        // Verify that the default values are present and correctly converted
        assertEquals("defaultString", config.getValue("my.string.prop", String.class));
        assertEquals(Integer.valueOf(123), config.getValue("my.int.prop", Integer.class));
        assertEquals(Boolean.TRUE, config.getValue("my.boolean.prop", Boolean.class));

        // Verify that a non‑existent property is not present
        assertFalse(config.getOptionalValue("non.existent.prop", String.class).isPresent());
    }
}
