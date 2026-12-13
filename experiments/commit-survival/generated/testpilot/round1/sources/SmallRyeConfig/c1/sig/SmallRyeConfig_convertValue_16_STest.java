package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_16_STest {

    @Test
    public void testConvertValue() {
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // Retrieve the ConfigValue for the key
        ConfigValue configValue = config.getConfigValue("my.int");
        assertNotNull("ConfigValue should not be null", configValue);
        assertEquals("42", configValue.getValue());

        // Use the built‑in Integer converter
        Converter<Integer> intConverter = Converters.newConverter(Integer.class);

        // Call the method under test
        Integer result = config.convertValue(configValue, intConverter);

        // Verify conversion result
        assertNotNull("Converted value should not be null", result);
        assertEquals(Integer.valueOf(42), result);
    }
}
