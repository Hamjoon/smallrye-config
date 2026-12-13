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

public class SmallRyeConfig_getMapIndexedKeys_13_STest {

    @Test
    public void testGetMapIndexedKeys() {
        // Prepare a ConfigSource that contains indexed map entries
        Map<String, String> props = new HashMap<>();
        props.put("my.map[0].key", "first");
        props.put("my.map[0].value", "1");
        props.put("my.map[1].key", "second");
        props.put("my.map[1].value", "2");
        // also add a non‑indexed entry to ensure it is ignored
        props.put("my.map.unrelated", "ignore");

        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Invoke the method under test
        Map<String, String> indexedKeys = config.getMapIndexedKeys("my.map");

        // Verify that the map contains the expected index‑to‑key mappings
        assertEquals("Expected exactly two indexed entries", 2, indexedKeys.size());
        assertEquals("first", indexedKeys.get("0"));
        assertEquals("second", indexedKeys.get("1"));

        // Verify that a non‑existent prefix yields an empty map
        Map<String, String> empty = config.getMapIndexedKeys("non.existent");
        assertTrue("Expected empty map for unknown prefix", empty.isEmpty());
    }
}
