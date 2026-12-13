package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.source.MapConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SmallRyeConfig_getValue_15_SBDTest {

    @Test
    public void testGetValue() {
        // Prepare a simple map‑based config source
        Map<String, String> data = new HashMap<>();
        data.put("my.str", "hello");
        data.put("my.int", "123");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", data, 100))
                .build();

        // 1. Normal conversion – String
        String str = config.getValue("my.str", Converters.STRING_CONVERTER);
        assertEquals("hello", str);

        // 2. Normal conversion – Integer
        Integer i = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(123), i);

        // 3. Special handling for ConfigValue converter
        ConfigValue cv = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(cv);
        assertEquals("my.int", cv.getName());
        assertEquals("123", cv.getValue());

        // 4. Optional conversion – should return Optional.of(value)
        Optional<Integer> opt = config.getValue("my.int",
                Converters.optionalConverter(Converters.INTEGER_CONVERTER));
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(123), opt.get());
    }
}
