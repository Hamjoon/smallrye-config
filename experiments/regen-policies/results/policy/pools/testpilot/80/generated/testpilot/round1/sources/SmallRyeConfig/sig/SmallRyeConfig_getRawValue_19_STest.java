package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_19_STest {

    @Test
    public void testGetRawValue() {
        // Create a simple ConfigSource that contains a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "rawValue");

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
                return "TestSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it has higher priority than default sources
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

        // Verify that getRawValue returns the exact string stored in the source
        String raw = config.getRawValue("my.prop");
        assertEquals("rawValue", raw);

        // Verify that a non‑existent key returns null
        assertNull(config.getRawValue("non.existent"));
    }
}
