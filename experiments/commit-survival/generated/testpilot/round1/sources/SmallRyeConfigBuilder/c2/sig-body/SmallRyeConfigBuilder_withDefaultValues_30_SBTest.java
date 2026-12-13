package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_30_SBTest {

    @Test
    public void testWithDefaultValues() {
        // Prepare a map with default configuration values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.test.key", "defaultValue");
        defaults.put("another.key", "anotherDefault");

        // Create a builder and add the defaults
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withDefaultValues(defaults);

        // Verify the fluent API returns the same builder instance
        assertSame("withDefaultValues should return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // The values supplied via withDefaultValues must be visible in the resulting config
        assertEquals("defaultValue", config.getValue("my.test.key", String.class));
        assertEquals("anotherDefault", config.getValue("another.key", String.class));

        // Adding more defaults should merge with the existing ones
        Map<String, String> moreDefaults = new HashMap<>();
        moreDefaults.put("my.test.key", "overriddenDefault"); // same key, new value
        moreDefaults.put("new.key", "newDefault");
        builder.withDefaultValues(moreDefaults);
        SmallRyeConfig config2 = builder.build();

        // The later call overwrites the previous value for the same key
        assertEquals("overriddenDefault", config2.getValue("my.test.key", String.class));
        // New key is added
        assertEquals("newDefault", config2.getValue("new.key", String.class));
        // Existing untouched key remains the same
        assertEquals("anotherDefault", config2.getValue("another.key", String.class));
    }
}
