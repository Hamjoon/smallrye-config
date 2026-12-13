package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;                     // SmallRye's ConfigValue
import org.eclipse.microprofile.config.ConfigValue as MpConfigValue; // MP ConfigValue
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
        // 1️⃣ Create a simple ConfigSource that provides a single property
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

            @Override
            public java.util.Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // 2️⃣ Build a SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)          // add the custom source
                .build();

        // 3️⃣ Retrieve the MP ConfigValue for the property and adapt it to SmallRye's ConfigValue
        MpConfigValue rawCv = config.getConfigValue("my.int");
        assertNotNull("MP ConfigValue should not be null", rawCv);
        assertEquals("42", rawCv.getValue());

        ConfigValue cv = new ConfigValue(
                rawCv.getName(),
                rawCv.getValue(),
                rawCv.getRawValue(),
                rawCv.getSourceName(),
                rawCv.getSourceOrdinal()
        );

        // 4️⃣ Successful conversion using a standard Integer converter
        Integer intResult = config.convertValue(cv, (String s) -> Integer.valueOf(s));
        assertEquals(Integer.valueOf(42), intResult);

        // 5️⃣ Converter that returns null – should trigger NoSuchElementException
        try {
            config.convertValue(cv, (String s) -> null);
            fail("Expected NoSuchElementException when converter returns null");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // 6️⃣ Converter that throws IllegalArgumentException – should be propagated
        try {
            config.convertValue(cv, (String s) -> {
                throw new IllegalArgumentException("cannot convert");
            });
            fail("Expected IllegalArgumentException for conversion failure");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
