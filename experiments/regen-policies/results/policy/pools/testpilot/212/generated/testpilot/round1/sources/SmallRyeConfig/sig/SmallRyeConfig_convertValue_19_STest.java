package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_19_STest {

    @Test
    public void testConvertValue() {
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "789");
        props.put("my.greeting", "hello");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ----- Integer conversion test -----
        ConfigValue intValue = config.getConfigValue("my.int");
        assertNotNull("ConfigValue for my.int should not be null", intValue);
        Integer convertedInt = config.convertValue(intValue, Converters.INTEGER);
        assertEquals("Converted integer value should match the property", Integer.valueOf(789), convertedInt);

        // ----- Custom String conversion test (upper‑casing) -----
        ConfigValue greetingValue = config.getConfigValue("my.greeting");
        assertNotNull("ConfigValue for my.greeting should not be null", greetingValue);
        Converter<String> upperCaseConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value == null ? null : value.toUpperCase();
            }
        };
        String convertedGreeting = config.convertValue(greetingValue, upperCaseConverter);
        assertEquals("Converted greeting should be upper‑cased", "HELLO", convertedGreeting);
    }
}
