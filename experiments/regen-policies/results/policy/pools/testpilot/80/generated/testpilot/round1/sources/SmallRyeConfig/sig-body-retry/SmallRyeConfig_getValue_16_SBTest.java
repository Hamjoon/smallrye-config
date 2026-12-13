package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_16_SBTest {

    @Test
    public void testGetValue() {
        // Build a config with a single property "my.prop" = "123"
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("my.prop", "123");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return "my.prop".equals(propertyName) ? "123" : null;
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // 1. Simple String conversion
        String stringValue = config.getValue("my.prop", Converters.STRING_CONVERTER);
        assertEquals("123", stringValue);

        // 2. Integer conversion
        Integer intValue = config.getValue("my.prop", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(123), intValue);

        // 3. ConfigValue conversion (the special CONFIG_VALUE_CONVERTER)
        ConfigValue configValue = config.getValue("my.prop", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("my.prop", configValue.getName());
        assertEquals("123", configValue.getValue());

        // 4. Optional<Integer> conversion via a custom optional converter
        Converter<Optional<Integer>> optionalIntConverter = s -> Optional.ofNullable(s)
                .map(Converters.INTEGER_CONVERTER::convert);
        Optional<Integer> optionalInt = config.getValue("my.prop", optionalIntConverter);
        assertTrue(optionalInt.isPresent());
        assertEquals(Integer.valueOf(123), optionalInt.get());

        // 5. Optional<ConfigValue> conversion – custom optional converter that wraps the
        //    CONFIG_VALUE_CONVERTER result
        Converter<Optional<ConfigValue>> optionalConfigValueConverter = s -> Optional.ofNullable(s)
                .map(Converters.CONFIG_VALUE_CONVERTER::convert);
        Optional<ConfigValue> optionalConfigValue = config.getValue("my.prop", optionalConfigValueConverter);
        assertTrue(optionalConfigValue.isPresent());
        ConfigValue cv = optionalConfigValue.get();
        assertEquals("my.prop", cv.getName());
        assertEquals("123", cv.getValue());
    }
}
