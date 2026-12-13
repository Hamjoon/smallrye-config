package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_25_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource that contains a map property.
        ConfigSource mapSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap(
                    "my.map", "a=1,b=2"
            );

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
                return "test-map-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources.
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // 1. Property is present – expect an Optional containing the parsed map.
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "my.map", String.class, Integer.class);

        assertTrue("Optional should be present for existing property", optionalMap.isPresent());

        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Key 'a' should map to 1", Integer.valueOf(1), map.get("a"));
        assertEquals("Key 'b' should map to 2", Integer.valueOf(2), map.get("b"));

        // 2. Property is absent – expect an empty Optional.
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "missing.map", String.class, Integer.class);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
