package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_21_SBTest {

    @Test
    public void testGetOptionalValue() {
        // A simple ConfigSource that provides a single property
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("test.key", "123");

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
                return 100;
            }
        };

        // Build a SmallRyeConfig instance that uses the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Existing key – should return a present Optional with the converted value
        Optional<Integer> present = config.getOptionalValue("test.key", Converters::toInteger);
        assertTrue("Optional should be present for existing key", present.isPresent());
        assertEquals("Converted value should match the property value", Integer.valueOf(123), present.get());

        // Missing key – should return an empty Optional
        Optional<Integer> absent = config.getOptionalValue("missing.key", Converters::toInteger);
        assertFalse("Optional should be empty for missing key", absent.isPresent());
    }
}
