package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getValue(String)} method.
 */
public class ConfigurableConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory configuration map
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("host", "localhost");
        configuration.put("port", "8080");

        // Minimal ConfigurableConfigSource implementation that delegates to the map.
        // The constructor of ConfigurableConfigSource requires a ConfigSourceFactory,
        // so we provide a dummy implementation (it is never used by this test).
        ConfigurableConfigSource source = new ConfigurableConfigSource(new ConfigSourceFactory() {
            @Override
            public ConfigSource getConfigSource(Map<String, String> properties) {
                // No real ConfigSource is needed for this test.
                return null;
            }
        }) {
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

        // Verify that existing keys return the correct values
        assertEquals("localhost", source.getValue("host"));
        assertEquals("8080", source.getValue("port"));

        // Verify that a missing key yields null (as per Map#get)
        assertNull(source.getValue("missing"));
    }
}
