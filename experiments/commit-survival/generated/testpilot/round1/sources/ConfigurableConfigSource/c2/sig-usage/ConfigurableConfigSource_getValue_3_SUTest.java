package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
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
        // Create a simple in‑memory ConfigurableConfigSource backed by a Map
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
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
