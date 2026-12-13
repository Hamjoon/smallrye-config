package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_SDTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource that contains a map property "my.map.key1" and "my.map.key2"
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "value1");
        props.put("my.map.key2", "value2");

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

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Existing map property – should return a populated Optional
        Optional<Map<String, String>> optMap = config.getOptionalValues("my.map", String.class, String.class);
        assertTrue("Optional should be present for existing property", optMap.isPresent());
        Map<String, String> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));

        // 2. Missing property – should return an empty Optional
        Optional<Map<String, String>> missing = config.getOptionalValues("non.existent", String.class, String.class);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
