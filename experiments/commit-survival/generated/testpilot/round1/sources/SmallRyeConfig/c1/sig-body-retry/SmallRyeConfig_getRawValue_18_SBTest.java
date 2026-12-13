package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

public class SmallRyeConfig_getRawValue_18_SBTest {

    @Test
    public void testGetRawValue() {
        // Prepare a simple in‑memory ConfigSource
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop", "rawValue");
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Existing property – should return the raw string value
        String raw = config.getRawValue("my.prop");
        assertEquals("rawValue", raw);

        // Missing property – should return null
        assertNull(config.getRawValue("non.existent"));
    }
}
