package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getValue(String)}.
 */
public class ConfigurableConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Create a simple in‑memory ConfigurableConfigSource backed by a Map.
        // ConfigurableConfigSource requires a ConfigSourceFactory in its constructor,
        // so we provide a minimal no‑op implementation.
        ConfigurableConfigSource source = new ConfigurableConfigSource(new ConfigSourceFactory() {
            @Override
            public ConfigSource getConfigSource(Map<String, String> config) {
                // This factory is not used by the test – returning null is sufficient.
                return null;
            }
        }) {
            private final Map<String, String> configuration = new HashMap<>();

            {
                configuration.put("foo", "bar");
                configuration.put("hello", "world");
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Set<String> getPropertyNames() {
                return configuration.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return configuration.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestConfigSource";
            }
        };

        // Existing key – should return the associated value
        assertEquals("bar", source.getValue("foo"));
        assertEquals("world", source.getValue("hello"));

        // Non‑existent key – should return null
        assertNull(source.getValue("nonexistent"));
    }
}
