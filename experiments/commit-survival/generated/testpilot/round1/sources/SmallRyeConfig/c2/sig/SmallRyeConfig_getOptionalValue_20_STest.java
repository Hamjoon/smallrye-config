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

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_20_STest {

    @Test
    public void testGetOptionalValue() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props;

            {
                Map<String, String> map = new HashMap<>();
                map.put("my.int", "42");
                map.put("my.bool", "true");
                props = Collections.unmodifiableMap(map);
            }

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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it wins over defaults
                return 500;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // 1. Existing property – should return a present Optional with the converted value
        Optional<Integer> intOpt = config.getOptionalValue("my.int", Converters::toInteger);
        assertTrue("Optional should be present for existing key", intOpt.isPresent());
        assertEquals("Converted value should match the property", Integer.valueOf(42), intOpt.get());

        // 2. Existing property with a different converter – Boolean
        Optional<Boolean> boolOpt = config.getOptionalValue("my.bool", Converters::toBoolean);
        assertTrue("Optional should be present for existing boolean key", boolOpt.isPresent());
        assertEquals("Converted boolean value should be true", Boolean.TRUE, boolOpt.get());

        // 3. Missing property – should return an empty Optional
        Optional<String> missingOpt = config.getOptionalValue("non.existent", Converters::toString);
        assertFalse("Optional should be empty for missing key", missingOpt.isPresent());
    }
}
