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

public class SmallRyeConfig_getOptionalValue_20_SBTest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple ConfigSource backed by a Map
        Map<String, String> data = new HashMap<>();
        data.put("my.int", "42");
        data.put("my.bool", "true");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the SmallRye ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // Existing key – should return a present Optional with the correctly converted value
        Optional<Integer> intOpt = config.getOptionalValue("my.int", Integer.class);
        assertTrue("Optional<Integer> should be present for existing key", intOpt.isPresent());
        assertEquals("Converted value should match the supplied property", Integer.valueOf(42), intOpt.get());

        // Existing key with a different type – conversion to Boolean
        Optional<Boolean> boolOpt = config.getOptionalValue("my.bool", Boolean.class);
        assertTrue("Optional<Boolean> should be present for existing key", boolOpt.isPresent());
        assertEquals("Converted Boolean value should be true", Boolean.TRUE, boolOpt.get());

        // Missing key – should return an empty Optional
        Optional<String> missingOpt = config.getOptionalValue("non.existent", String.class);
        assertFalse("Optional<String> should be empty for a missing key", missingOpt.isPresent());
    }
}
