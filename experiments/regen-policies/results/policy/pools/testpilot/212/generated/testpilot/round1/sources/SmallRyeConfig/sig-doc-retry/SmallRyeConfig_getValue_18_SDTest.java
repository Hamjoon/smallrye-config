package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_18_SDTest {

    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // 1. Build a SmallRyeConfig with a simple in‑memory ConfigSource
        // --------------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.int", "42");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // a high ordinal to make sure it wins over defaults
                return 300;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // --------------------------------------------------------------------
        // 2. Successful conversion using a built‑in converter
        // --------------------------------------------------------------------
        int intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals("The integer value should be converted correctly", 42, intValue);

        // --------------------------------------------------------------------
        // 3. Successful conversion using a custom (lambda) converter
        // --------------------------------------------------------------------
        // Convert the same string to a Boolean (non‑existent key will be false)
        // For demonstration we add another property via a second source.
        ConfigSource boolSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.bool", "true");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "boolSource";
            }

            @Override
            public int getOrdinal() {
                return 300;
            }
        };

        // Re‑build config with the additional source
        config = new SmallRyeConfigBuilder()
                .withSources(testSource, boolSource)
                .build();

        Boolean boolValue = config.getValue("my.bool", s -> Boolean.valueOf(s));
        assertTrue("The boolean value should be true", boolValue);

        // --------------------------------------------------------------------
        // 4. Missing property should result in NoSuchElementException
        // --------------------------------------------------------------------
        try {
            config.getValue("non.existent", Converters.STRING);
            fail("Expected NoSuchElementException for a missing configuration key");
        } catch (NoSuchElementException expected) {
            // expected path – nothing to do
        }
    }
}
