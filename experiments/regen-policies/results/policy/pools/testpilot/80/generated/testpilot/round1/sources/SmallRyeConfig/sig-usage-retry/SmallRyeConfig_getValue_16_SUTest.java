package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_16_SUTest {

    /**
     * Verifies that {@link SmallRyeConfig#getValue(String, Converter)} correctly converts
     * existing properties and throws {@link NoSuchElementException} for missing ones.
     */
    @Test
    public void testGetValue() {
        // ----------------------------------------------------------------------
        // 1. Build a SmallRyeConfig instance with an in‑memory ConfigSource
        // ----------------------------------------------------------------------
        Map<String, String> data = new HashMap<>();
        data.put("my.int", "42");
        data.put("my.bool", "true");
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new InMemoryConfigSource(data))
                .build();

        // ----------------------------------------------------------------------
        // 2. Retrieve and convert an integer property
        // ----------------------------------------------------------------------
        Integer intValue = config.getValue("my.int", (Converter<Integer>) s -> Integer.valueOf(s));
        assertEquals(Integer.valueOf(42), intValue);

        // ----------------------------------------------------------------------
        // 3. Retrieve and convert a boolean property
        // ----------------------------------------------------------------------
        Boolean boolValue = config.getValue("my.bool", (Converter<Boolean>) s -> Boolean.valueOf(s));
        assertEquals(Boolean.TRUE, boolValue);

        // ----------------------------------------------------------------------
        // 4. Verify that a missing property results in NoSuchElementException
        // ----------------------------------------------------------------------
        try {
            config.getValue("missing.key", (Converter<String>) s -> s);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }

    /**
     * Very small {@link ConfigSource} implementation that simply returns the supplied map.
     */
    private static class InMemoryConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        InMemoryConfigSource(Map<String, String> properties) {
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return InMemoryConfigSource.class.getSimpleName();
        }

        @Override
        public int getOrdinal() {
            // High enough to win over default sources
            return 500;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }
}
