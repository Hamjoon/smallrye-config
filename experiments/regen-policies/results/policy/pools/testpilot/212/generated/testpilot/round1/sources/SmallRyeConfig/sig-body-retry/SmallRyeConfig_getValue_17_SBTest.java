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

public class SmallRyeConfig_getValue_17_SBTest {

    @Test
    public void testGetValue() {
        // Config source that provides indexed properties with a higher ordinal
        ConfigSource indexedSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop[0]", "x");
                props.put("my.prop[1]", "y");
                props.put("my.prop[2]", "z");
                props.put("my.int", "42");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "indexedSource";
            }

            @Override
            public int getOrdinal() {
                return 200; // higher priority
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Config source that provides a comma‑separated value with a lower ordinal
        ConfigSource commaSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "a,b,c");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "commaSource";
            }

            @Override
            public int getOrdinal() {
                return 100; // lower priority
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the configuration with both sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(indexedSource, commaSource)
                .build();

        // 1. Verify that a simple (non‑array) value is converted correctly
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Verify that the array value prefers the indexed properties because they have higher ordinal
        String[] arrayValue = config.getValue("my.prop", String[].class);
        assertArrayEquals(new String[] { "x", "y", "z" }, arrayValue);
    }
}
