package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getValue(String)} contract.
 */
public class ConfigurableConfigSource_getValue_3_SBUTest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * used only for testing {@code getValue}.
     */
    private static class TestConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> configuration;

        TestConfigSource(final Map<String, String> configuration) {
            this.configuration = configuration;
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return configuration.keySet();
        }

        @Override
        public String getValue(final String propertyName) {
            // The contract of ConfigSource#getValue is to return null for unknown keys.
            return configuration.get(propertyName);
        }

        @Override
        public String getName() {
            return TestConfigSource.class.getSimpleName();
        }
    }

    @Test
    public void testGetValue() {
        // Arrange: create a map with a few known properties.
        final Map<String, String> configMap = new HashMap<>();
        configMap.put("foo", "bar");
        configMap.put("hello", "world");
        configMap.put("empty", "");

        final ConfigurableConfigSource source = new TestConfigSource(configMap);

        // Act & Assert: known keys return their associated values.
        assertEquals("bar", source.getValue("foo"));
        assertEquals("world", source.getValue("hello"));
        assertEquals("", source.getValue("empty"));

        // Unknown key should yield null.
        assertNull(source.getValue("missing"));

        // Null key should also yield null (Map#get returns null for null key in this context).
        assertNull(source.getValue(null));
    }
}
