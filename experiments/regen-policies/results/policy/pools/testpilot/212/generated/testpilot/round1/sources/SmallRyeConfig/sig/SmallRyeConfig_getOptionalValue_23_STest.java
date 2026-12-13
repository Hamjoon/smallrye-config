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

public class SmallRyeConfig_getOptionalValue_23_STest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple ConfigSource with a single known property
        Map<String, String> props = new HashMap<>();
        props.put("test.int", "42");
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
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Obtain a converter for Integer
        SmallRyeConfig.Converter<Integer> intConverter = Converters.newConverter(Integer.class);

        // 1. Property exists – should return a non‑empty Optional with the correct value
        Optional<Integer> present = config.getOptionalValue("test.int", intConverter);
        assertTrue("Optional should be present for existing property", present.isPresent());
        assertEquals("Converted value should match the property value", Integer.valueOf(42), present.get());

        // 2. Property does not exist – should return an empty Optional
        Optional<Integer> absent = config.getOptionalValue("non.existent", intConverter);
        assertFalse("Optional should be empty for missing property", absent.isPresent());
    }
}
