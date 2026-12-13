package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link ConfigurableConfigSource#getValue(String)}.
 */
public class ConfigurableConfigSource_getValue_3_STest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * that stores properties in a {@link HashMap}.  Only the methods required
     * for the test are implemented.
     */
    private static class SimpleConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> data = new HashMap<>();

        /** Adds or replaces a property in the source. */
        void set(String key, String value) {
            data.put(key, value);
        }

        @Override
        public String getName() {
            return "simple-test-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Map<String, String> getProperties() {
            return data;
        }

        @Override
        public String getValue(String propertyName) {
            // The contract of ConfigurableConfigSource#getValue is to return the
            // associated value or {@code null} if the property is not present.
            return data.get(propertyName);
        }
    }

    @Test
    public void testGetValue() {
        SimpleConfigSource source = new SimpleConfigSource();

        // Populate the source with a known property.
        source.set("app.timeout", "30s");
        source.set("app.enabled", "true");

        // Existing keys must return the correct values.
        assertEquals("30s", source.getValue("app.timeout"));
        assertEquals("true", source.getValue("app.enabled"));

        // A missing key must return {@code null}.
        assertNull(source.getValue("app.missing"));
    }
}
