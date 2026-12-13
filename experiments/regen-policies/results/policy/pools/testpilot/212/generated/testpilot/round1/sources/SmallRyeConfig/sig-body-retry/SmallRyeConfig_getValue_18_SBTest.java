package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.spi.Converter;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_18_SBTest {

    @Test
    public void testGetValue() {
        // Build a config containing a single property
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(Collections.singletonMap("my.prop", "123"), "test-source"))
                .build();

        // 1. Simple String conversion
        String stringValue = config.getValue("my.prop", Converters.STRING_CONVERTER);
        assertEquals("123", stringValue);

        // 2. Integer conversion
        Integer intValue = config.getValue("my.prop", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(123), intValue);

        // 3. Direct ConfigValue conversion
        ConfigValue configValue = config.getValue("my.prop", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("my.prop", configValue.getName());
        assertEquals("123", configValue.getValue());

        // 4. Optional conversion (Optional<String>)
        Converter<Optional<String>> optionalStringConverter = Converters.optional(Converters.STRING_CONVERTER);
        Optional<String> optionalValue = config.getValue("my.prop", optionalStringConverter);
        assertTrue(optionalValue.isPresent());
        assertEquals("123", optionalValue.get());
    }
}
