package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        // Minimal ConfigSourceFactory implementation – it never supplies any ConfigSource.
        ConfigSourceFactory emptyFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader,
                                                          Map<String, String> properties) {
                return Collections.emptyList();
            }
        };

        // Create a minimal concrete instance of ConfigurableConfigSource.
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory) {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                // No values are stored; always return null.
                return null;
            }
            // getProperties() is already implemented in ConfigurableConfigSource
            // and returns a new HashMap each time.
        };

        // First call – should return a non‑null, empty map.
        Map<String, String> first = source.getProperties();
        assertNotNull("First properties map must not be null", first);
        assertTrue("First properties map must be empty", first.isEmpty());

        // Mutate the first map and ensure it does not affect subsequent calls.
        first.put("key", "value");
        assertEquals("First map should contain the inserted entry", "value", first.get("key"));
        assertEquals("First map size should be 1 after insertion", 1, first.size());

        // Second call – should return a fresh map, independent of the first.
        Map<String, String> second = source.getProperties();
        assertNotNull("Second properties map must not be null", second);
        assertTrue("Second properties map must be empty (independent of first)", second.isEmpty());
        assertNotSame("Each call to getProperties() must return a new map instance", first, second);
    }
}
