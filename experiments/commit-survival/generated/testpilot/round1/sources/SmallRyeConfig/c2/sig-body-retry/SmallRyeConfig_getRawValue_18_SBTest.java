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

public class SmallRyeConfig_getRawValue_18_SBTest {

    @Test
    public void testGetRawValue() {
        // Prepare a simple ConfigSource with known properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("app.name", "SmallRye");
                props.put("app.port", "8080");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to ensure it wins over any default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Existing property – should return the raw string value
        assertEquals("SmallRye", config.getRawValue("app.name"));
        assertEquals("8080", config.getRawValue("app.port"));

        // Non‑existent property – should return null
        assertNull(config.getRawValue("app.missing"));
    }
}
