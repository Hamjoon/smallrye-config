package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getMapKeys_12_STest {

    @Test
    public void testGetMapKeys() {
        // Build a config with a simple in‑memory ConfigSource
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.map.key1", "value1");
                put("my.map.key2", "value2");
                put("my.map.nested.key3", "value3");
                put("other.prop", "other");
            }};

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

            // Required by the ConfigSource contract in recent MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        });

        SmallRyeConfig config = builder.build();

        // Retrieve the map for the prefix "my.map"
        Map<String, String> map = config.getValues("my.map");

        // Verify that all expected entries are present
        assertEquals("The map should contain three entries", 3, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
        assertEquals("value3", map.get("nested.key3"));

        // A non‑existent prefix should yield an empty map
        Map<String, String> empty = config.getValues("nonexistent");
        assertTrue("Map for an unknown prefix must be empty", empty.isEmpty());
    }
}
