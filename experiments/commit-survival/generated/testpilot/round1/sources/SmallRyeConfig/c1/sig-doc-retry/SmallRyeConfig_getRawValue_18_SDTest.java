package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_18_SDTest {

    @Test
    public void testGetRawValue() {
        // Prepare a simple ConfigSource with a few entries
        final Map<String, String> data = new HashMap<>();
        data.put("app.name", "SmallRye");
        data.put("app.port", "8080");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // ordinary priority
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1. Existing property – raw value should be returned unchanged
        assertEquals("SmallRye", config.getRawValue("app.name"));
        assertEquals("8080", config.getRawValue("app.port"));

        // 2. Non‑existent property – should return null
        assertNull(config.getRawValue("app.missing"));

        // 3. Null argument – SmallRyeConfig#getRawValue throws IllegalArgumentException
        try {
            config.getRawValue(null);
            fail("Expected IllegalArgumentException when property name is null");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
