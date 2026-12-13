package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_18_SBUTest {

    @Test
    public void testGetValue() {
        // Build a SmallRyeConfig with a single property
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(Map.of("my.int", "42"), "test-source"))
                .build();

        // 1. Normal conversion to Integer
        Integer intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Conversion to ConfigValue (the special CONFIG_VALUE_CONVERTER branch)
        ConfigValue configValue = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("my.int", configValue.getName());
        assertEquals("42", configValue.getValue());

        // 3. Optional<ConfigValue> conversion (OptionalConverter wrapping CONFIG_VALUE_CONVERTER)
        Optional<ConfigValue> optionalConfigValue = config.getValue("my.int",
                Converters.optional(Converters.CONFIG_VALUE_CONVERTER));
        assertTrue(optionalConfigValue.isPresent());
        assertEquals(configValue, optionalConfigValue.get());
    }
}
