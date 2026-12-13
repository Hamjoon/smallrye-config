package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_33_STest {

    @Test
    public void testWithDefaultValues() {
        // Prepare a map with default configuration values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "defaultValue");
        defaults.put("numeric.prop", "123");

        // Build a SmallRyeConfig using the defaults
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults)
                .build();

        // Verify that the default values are present in the resulting config
        assertEquals("defaultValue", config.getValue("my.prop", String.class));
        assertEquals(Integer.valueOf(123), config.getValue("numeric.prop", Integer.class));

        // Verify that a non‑existent property is not present
        assertFalse(config.getOptionalValue("missing.prop", String.class).isPresent());
    }
}
