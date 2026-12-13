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

public class SmallRyeConfig_getMapKeys_12_STest {

    @Test
    public void testGetMapKeys() {
        // Prepare a simple ConfigSource with a few properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.map.key1", "value1");
                put("my.map.key2", "value2");
                put("other.prop", "other");
            }};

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
                return 100;
            }

            // New method required by the ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the map for the prefix "my.map"
        Map<String, String> map = config.getMapKeys("my.map");

        // Verify that the map contains the expected entries
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
        assertFalse("Map should not contain unexpected key", map.containsKey("other.prop"));

        // Verify that a non‑existent prefix yields an empty map
        Map<String, String> empty = config.getMapKeys("non.existent");
        assertTrue("Map for a non‑existent prefix should be empty", empty.isEmpty());
    }
}
