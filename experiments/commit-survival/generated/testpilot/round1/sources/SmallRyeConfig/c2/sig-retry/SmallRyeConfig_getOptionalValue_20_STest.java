package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_20_STest {

    @Test
    public void testGetOptionalValue() {
        // Create a simple ConfigSource that provides a few properties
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

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // add our test source
                .build();

        // 1. Existing property – should return a present Optional with the converted value
        Optional<Integer> intOpt = config.getOptionalValue("my.int", Integer.class);
        assertTrue("Optional should be present for existing key", intOpt.isPresent());
        assertEquals("Converted value should match the property", Integer.valueOf(42), intOpt.get());

        // 2. Existing property with a different type – Boolean
        Optional<Boolean> boolOpt = config.getOptionalValue("my.bool", Boolean.class);
        assertTrue("Optional should be present for existing boolean key", boolOpt.isPresent());
        assertEquals("Converted boolean value should be true", Boolean.TRUE, boolOpt.get());

        // 3. Missing property – should return an empty Optional
        Optional<String> missingOpt = config.getOptionalValue("non.existent", String.class);
        assertFalse("Optional should be empty for missing key", missingOpt.isPresent());
    }
}
