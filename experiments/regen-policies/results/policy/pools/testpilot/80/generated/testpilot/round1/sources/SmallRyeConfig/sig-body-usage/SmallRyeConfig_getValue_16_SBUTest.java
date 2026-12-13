package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_16_SBUTest {

    @Test
    public void testGetValue() {
        // Build a SmallRyeConfig with a couple of simple properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(
                        Map.of(
                                "my.int", "42",
                                "my.str", "hello"
                        ),
                        "test-source"))
                .build();

        // 1. Normal conversion – integer
        Integer intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Special handling for ConfigValue converter
        ConfigValue configValue = config.getValue("my.str", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("hello", configValue.getValue());

        // 3. Optional<ConfigValue> handling via OptionalConverter
        @SuppressWarnings("unchecked")
        Converter<Optional<ConfigValue>> optionalConfigValueConverter =
                (Converter<Optional<ConfigValue>>) Converters.optional(Converters.CONFIG_VALUE_CONVERTER);
        Optional<ConfigValue> optionalConfigValue = config.getValue("my.str", optionalConfigValueConverter);
        assertTrue(optionalConfigValue.isPresent());
        assertEquals("hello", optionalConfigValue.get().getValue());
    }
}
