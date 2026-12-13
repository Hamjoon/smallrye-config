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

public class SmallRyeConfig_getRawValue_19_SBTest {

    @Test
    public void testGetRawValue() {
        // Create a simple ConfigSource that contains a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "rawValue");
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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to ensure it wins over any default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Verify that the raw value is returned correctly
        assertEquals("rawValue", config.getRawValue("my.prop"));

        // Verify that a missing property yields null
        assertNull(config.getRawValue("non.existent"));
    }
}
