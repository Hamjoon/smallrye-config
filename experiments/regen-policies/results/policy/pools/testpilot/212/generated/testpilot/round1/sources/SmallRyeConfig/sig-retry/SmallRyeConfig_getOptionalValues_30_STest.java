package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_30_STest {

    @Test
    public void testGetOptionalValues() {
        // ---------- Part 1: config with map entries ----------
        ConfigSource sourceWithValues = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.map.foo", "10");
                put("my.map.bar", "20");
            }};

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source-with-values";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig configWithValues = new SmallRyeConfigBuilder()
                .withSources(sourceWithValues)
                .build();

        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Optional<Map<String, Integer>> optionalMap = configWithValues.getOptionalValues(
                "my.map",
                Converters::toString,
                Converters::toInteger,
                mapFactory);

        assertTrue("Optional map should be present when properties exist", optionalMap.isPresent());
        Map<String, Integer> resultMap = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, resultMap.size());
        assertEquals(Integer.valueOf(10), resultMap.get("foo"));
        assertEquals(Integer.valueOf(20), resultMap.get("bar"));

        // ---------- Part 2: config without matching entries ----------
        ConfigSource emptySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "empty-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder()
                .withSources(emptySource)
                .build();

        Optional<Map<String, Integer>> emptyOptional = emptyConfig.getOptionalValues(
                "my.map",
                Converters::toString,
                Converters::toInteger,
                mapFactory);

        assertFalse("Optional map should be empty when no matching properties are present", emptyOptional.isPresent());
    }
}
