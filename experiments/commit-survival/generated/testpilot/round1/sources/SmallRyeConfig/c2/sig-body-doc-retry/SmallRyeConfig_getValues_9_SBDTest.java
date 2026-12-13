package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, io.smallrye.config.Converter, io.smallrye.config.Converter, IntFunction)}.
 */
public class SmallRyeConfig_getValues_9_SBDTest {

    /**
     * Simple {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleMapConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @Test
    public void testGetValues() {
        // Prepare a configuration source with sub‑properties under "my.map"
        Map<String, String> source = new HashMap<>();
        source.put("my.map.key1", "10");
        source.put("my.map.key2", "20");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new SimpleMapConfigSource("test-source", 100, source))
                .build();

        // Use String keys and Integer values
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters::toString,
                Converters::toInteger,
                mapFactory);

        // Verify the map content
        assertThat(result, Matchers.aMapWithSize(2));
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));
        // Ensure no unexpected keys are present
        assertFalse(result.containsKey("my.map"));
    }
}
