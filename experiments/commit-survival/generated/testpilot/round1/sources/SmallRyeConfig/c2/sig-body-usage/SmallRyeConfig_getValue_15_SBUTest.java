package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple map‑based config source
        Map<String, String> props = Map.of(
                "my.int", "42",
                "my.str", "hello"
        );
        PropertiesConfigSource source = new PropertiesConfigSource(props, "test-source", 100);

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Normal conversion – Integer
        Integer intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Normal conversion – String
        String strValue = config.getValue("my.str", Converters.STRING_CONVERTER);
        assertEquals("hello", strValue);

        // 3. Request a ConfigValue (the special CONFIG_VALUE_CONVERTER)
        ConfigValue cv = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(cv);
        assertEquals("my.int", cv.getName());
        assertEquals("42", cv.getValue());

        // 4. Optional conversion – present value
        Optional<Integer> optInt = config.getValue("my.int", Converters.optional(Converters.INTEGER_CONVERTER));
        assertTrue(optInt.isPresent());
        assertEquals(Integer.valueOf(42), optInt.get());

        // 5. Optional conversion – ConfigValue wrapped in Optional
        Optional<ConfigValue> optCv = config.getValue("my.int", Converters.optional(Converters.CONFIG_VALUE_CONVERTER));
        assertTrue(optCv.isPresent());
        ConfigValue cvFromOpt = optCv.get();
        assertEquals("my.int", cvFromOpt.getName());
        assertEquals("42", cvFromOpt.getValue());
    }
}
