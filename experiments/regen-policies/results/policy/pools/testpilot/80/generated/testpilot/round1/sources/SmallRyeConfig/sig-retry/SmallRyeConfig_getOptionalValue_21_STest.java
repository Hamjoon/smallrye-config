package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_21_STest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> data = new HashMap<>();
        data.put("my.int", "42");               // present property
        data.put("my.string", "hello world");   // another property for sanity

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String key) {
                return data.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Existing key – should return a non‑empty Optional with the converted value
        Optional<Integer> present = config.getOptionalValue("my.int", Converters::INTEGER);
        assertTrue("Optional should be present for existing key", present.isPresent());
        assertEquals("Converted value should match the source string", Integer.valueOf(42), present.get());

        // 2. Missing key – should return an empty Optional
        Optional<Integer> missing = config.getOptionalValue("non.existent", Converters::INTEGER);
        assertFalse("Optional should be empty for missing key", missing.isPresent());

        // 3. Existing key with a different converter – sanity check that the correct converter is used
        Optional<String> stringVal = config.getOptionalValue("my.string", Converters::STRING);
        assertTrue(stringVal.isPresent());
        assertEquals("hello world", stringVal.get());
    }
}
