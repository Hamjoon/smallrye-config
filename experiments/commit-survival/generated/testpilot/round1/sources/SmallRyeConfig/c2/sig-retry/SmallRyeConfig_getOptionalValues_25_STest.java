package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_25_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with a map of properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "value1");
        props.put("my.map.key2", "value2");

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

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Verify that a present map is returned correctly
        Optional<Map<String, String>> optionalMap = config.getOptionalValues("my.map", String.class, String.class);
        assertTrue("Optional should be present for existing prefix", optionalMap.isPresent());

        Map<String, String> resultMap = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, resultMap.size());
        assertEquals("value1", resultMap.get("key1"));
        assertEquals("value2", resultMap.get("key2"));

        // 2. Verify that a missing prefix yields an empty Optional
        Optional<Map<String, String>> missing = config.getOptionalValues("non.existent", String.class, String.class);
        assertFalse("Optional should be empty for non‑existent prefix", missing.isPresent());
    }
}
