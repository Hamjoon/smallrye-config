package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Class)}.
 */
public class SmallRyeConfig_getValue_14_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source
        final Map<String, String> data = new HashMap<>();
        data.put("my.int", "42");
        data.put("my.bool", "true");
        data.put("my.string", "hello");
        data.put("bad.int", "notanint");

        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestSource";
            }
        };

        // Build the configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ----- Normal conversions -----
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        Boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertTrue(boolValue);

        String stringValue = config.getValue("my.string", String.class);
        assertEquals("hello", stringValue);

        // ----- Missing property -----
        try {
            config.getValue("missing.key", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // ----- Conversion failure -----
        try {
            config.getValue("bad.int", Integer.class);
            fail("Expected ConfigException for conversion failure");
        } catch (ConfigException expected) {
            // expected
        }
    }
}
