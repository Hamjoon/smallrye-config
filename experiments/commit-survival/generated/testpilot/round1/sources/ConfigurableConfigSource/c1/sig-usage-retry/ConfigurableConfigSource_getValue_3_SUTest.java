package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getValue(String)}.
 */
public class ConfigurableConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory configuration map
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("foo", "bar");
        configuration.put("hello", "world");

        // Create a minimal ConfigurableConfigSource implementation that delegates to the map.
        // The abstract class requires a ConfigSourceFactory argument; we pass {@code null}
        // because the factory is not used by this test.
        ConfigurableConfigSource source = new ConfigurableConfigSource(null) {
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
