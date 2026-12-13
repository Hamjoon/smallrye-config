package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_23_SBTest {

    @Test
    public void testGetOptionalValue() {
        // Create a simple ConfigSource that supplies a single property
        ConfigSource source = new ConfigSource() {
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

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .withSources(source)
                .build();

        // Converter for Integer values
        Converter<Integer> intConverter = Integer::valueOf;

        // 1. Property is present – Optional should contain the converted value
        Optional<Integer> present = config.getOptionalValue("my.int", intConverter);
        assertTrue("Optional should be present for existing property", present.isPresent());
        assertEquals("Converted value should match the property value", Integer.valueOf(42), present.get());

        // 2. Property is absent – Optional should be empty
        Optional<Integer> absent = config.getOptionalValue("missing.int", intConverter);
        assertFalse("Optional should be empty for missing property", absent.isPresent());
    }
}
