package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_19_SDTest {

    @Test
    public void testConvertValue() {
        // Create a simple ConfigSource that provides a single property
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 275;
            }
        };

        // Build a SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // Retrieve the ConfigValue for the property
        ConfigValue cv = config.getConfigValue("my.int");
        assertNotNull("ConfigValue should not be null", cv);
        assertEquals("42", cv.getValue());

        // 1️⃣ Successful conversion using a standard Integer converter
        Integer intResult = config.convertValue(cv, Integer::valueOf);
        assertEquals(Integer.valueOf(42), intResult);

        // 2️⃣ Converter that returns null – should trigger NoSuchElementException
        try {
            config.convertValue(cv, s -> null);
            fail("Expected NoSuchElementException when converter returns null");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // 3️⃣ Converter that throws IllegalArgumentException – should be propagated
        try {
            config.convertValue(cv, s -> {
                throw new IllegalArgumentException("cannot convert");
            });
            fail("Expected IllegalArgumentException for conversion failure");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
