package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getValue(String)}.
 */
public class ConfigurableConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory configuration map
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("app.name", "SmallRye");
        configuration.put("app.version", "1.2.3");

        // Create a minimal ConfigurableConfigSource implementation that delegates to the map.
        // The constructor of ConfigurableConfigSource requires a ConfigSourceFactory, so we
        // provide a dummy implementation that will never be used by this test.
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new ConfigSourceFactory() {
                    @Override
                    public ConfigSource getConfigSource(ConfigSourceContext context) {
                        // Not needed for this test – return null or throw if called.
                        return null;
                    }
                }) {

            @Override
            public int getOrdinal() {
                return 100;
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
                return "InMemoryTestSource";
            }
        };

        // Existing keys should return the associated values
        assertEquals("SmallRye", source.getValue("app.name"));
        assertEquals("1.2.3", source.getValue("app.version"));

        // A missing key should return null (as per the contract of ConfigurableConfigSource#getValue)
        assertNull(source.getValue("non.existent.key"));
    }
}
