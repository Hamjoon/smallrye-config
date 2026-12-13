package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getValue(String)} contract.
 */
public class ConfigurableConfigSource_getValue_3_SUTest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * used only for exercising {@code getValue}.
     */
    private static class InMemoryConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> configuration;

        InMemoryConfigSource(Map<String, String> configuration) {
            this.configuration = new HashMap<>(configuration);
        }

        @Override
        public int getOrdinal() {
            return 275;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(configuration.keySet());
        }

        @Override
        public String getValue(String propertyName) {
            return configuration.get(propertyName);
        }

        @Override
        public String getName() {
            return InMemoryConfigSource.class.getSimpleName();
        }

        // ConfigurableConfigSource may define additional mutating methods;
        // they are not required for this test.
    }

    @Test
    public void testGetValue() {
        // Arrange: create a source with a known key/value pair.
        Map<String, String> data = new HashMap<>();
        data.put("app.timeout", "30");
        data.put("app.name", "SmallRye");
        ConfigurableConfigSource source = new InMemoryConfigSource(data);

        // Act & Assert: existing keys return the correct values.
        assertEquals("30", source.getValue("app.timeout"));
        assertEquals("SmallRye", source.getValue("app.name"));

        // Act & Assert: unknown key returns null (as per Map#get behaviour).
        assertNull(source.getValue("non.existent"));
    }
}
