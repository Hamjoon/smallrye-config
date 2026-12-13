package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Prepare a simple ConfigSource that contains a single property
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        ConfigSource source = new ConfigSource() {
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
                // low ordinal so it does not override anything else
                return 100;
            }
        };

        // -----------------------------------------------------------------
        // Build a SmallRyeConfig instance that uses the above source
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 1) Normal conversion – String "42" to Integer 42
        // -----------------------------------------------------------------
        Integer intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(42), intValue);

        // -----------------------------------------------------------------
        // 2) Request a ConfigValue – the method should return the raw ConfigValue
        // -----------------------------------------------------------------
        ConfigValue configValue = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("42", configValue.getValue());

        // -----------------------------------------------------------------
        // 3) Optional conversion – the method should wrap the result in Optional
        // -----------------------------------------------------------------
        Optional<Integer> optional = config.getValue("my.int", Converters.optional(Converters.INTEGER_CONVERTER));
        assertTrue(optional.isPresent());
        assertEquals(Integer.valueOf(42), optional.get());
    }
}
