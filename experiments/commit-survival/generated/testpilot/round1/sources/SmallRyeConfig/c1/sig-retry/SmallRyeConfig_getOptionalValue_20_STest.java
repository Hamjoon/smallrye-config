package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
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
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Ensure it overrides any default source
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Existing property – should return a present Optional with the converted value
        Converter<Integer> intConverter = (String s) -> Integer.valueOf(s);
        Optional<Integer> present = config.getOptionalValue("my.int", intConverter);
        assertTrue("Optional should be present for existing property", present.isPresent());
        assertEquals("Converted value should match the property value", Integer.valueOf(42), present.get());

        // 2. Missing property – should return an empty Optional
        Optional<Integer> missing = config.getOptionalValue("non.existent", intConverter);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
