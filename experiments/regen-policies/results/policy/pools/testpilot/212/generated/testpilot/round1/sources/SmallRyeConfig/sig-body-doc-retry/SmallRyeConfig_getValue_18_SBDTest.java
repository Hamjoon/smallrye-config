package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.Converters;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_18_SBDTest {

    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // Prepare a configuration with a few known keys
        // --------------------------------------------------------------------
        Map<String, String> data = new HashMap<>();
        data.put("my.int", "42");
        data.put("my.str", "hello");
        data.put("my.bool", "true");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", data, 100))
                .build();

        // --------------------------------------------------------------------
        // 1. Simple conversion using built‑in converters
        // --------------------------------------------------------------------
        int intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals(42, intValue);

        String strValue = config.getValue("my.str", Converters.STRING);
        assertEquals("hello", strValue);

        boolean boolValue = config.getValue("my.bool", Converters.BOOLEAN);
        assertTrue(boolValue);

        // --------------------------------------------------------------------
        // 2. Optional conversion – the Optional wrapper is supplied by the
        //    Converters.optionalConverter() helper
        // --------------------------------------------------------------------
        Optional<Integer> optInt = config.getValue("my.int",
                Converters.optionalConverter(Converters.INTEGER));
        assertTrue(optInt.isPresent());
        assertEquals(Integer.valueOf(42), optInt.get());

        // --------------------------------------------------------------------
        // 3. Direct ConfigValue conversion – the special CONFIG_VALUE_CONVERTER
        //    returns the underlying ConfigValue instance
        // --------------------------------------------------------------------
        ConfigValue cv = config.getValue("my.str", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(cv);
        assertEquals("hello", cv.getValue());

        // --------------------------------------------------------------------
        // 4. Missing key – getValue should throw NoSuchElementException
        // --------------------------------------------------------------------
        try {
            config.getValue("missing.key", Converters.STRING);
            fail("Expected NoSuchElementException for missing key");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
