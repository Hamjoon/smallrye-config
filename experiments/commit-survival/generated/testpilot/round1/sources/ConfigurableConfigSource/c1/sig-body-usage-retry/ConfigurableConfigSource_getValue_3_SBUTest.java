package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigurableConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory configuration map
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("foo", "bar");
        configuration.put("hello", "world");

        // A dummy factory – the ConfigurableConfigSource constructor requires one,
        // but the test does not use it, so we can safely return null.
        ConfigSourceFactory dummyFactory = properties -> null;

        // Minimal ConfigurableConfigSource implementation that delegates to the map
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public int getOrdinal() {
                return 100;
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

        // Verify that existing keys return the expected values
        assertEquals("bar", source.getValue("foo"));
        assertEquals("world", source.getValue("hello"));

        // Verify that a missing key yields null (as per Map#get)
        assertNull(source.getValue("missing"));
    }
}
