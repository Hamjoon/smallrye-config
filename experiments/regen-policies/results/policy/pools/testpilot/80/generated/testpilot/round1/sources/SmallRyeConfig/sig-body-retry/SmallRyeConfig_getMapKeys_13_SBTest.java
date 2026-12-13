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

public class SmallRyeConfig_getMapKeys_13_SBTest {

    @Test
    public void testGetMapKeys() {
        // Prepare a simple ConfigSource with a few properties
        final Map<String, String> props = new HashMap<>();
        props.put("my.prefix.key1", "value1");
        props.put("my.prefix.key2", "value2");
        props.put("my.prefix.sub.key3", "value3");
        props.put("other.key", "otherValue");

        ConfigSource testSource = new ConfigSource() {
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

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Invoke getMapKeys with the prefix "my.prefix"
        Map<String, String> mapKeys = config.getMapKeys("my.prefix");

        // Verify that the map contains the expected entries
        assertEquals("Expected three entries for the given prefix", 3, mapKeys.size());
        assertEquals("my.prefix.key1", mapKeys.get("key1"));
        assertEquals("my.prefix.key2", mapKeys.get("key2"));
        assertEquals("my.prefix.sub.key3", mapKeys.get("sub.key3"));

        // Ensure that a non‑matching property is not present
        assertFalse("Map should not contain entries for unrelated keys", mapKeys.containsKey("other"));
    }
}
