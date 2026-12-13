package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBDUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Prepare an in‑memory config source with a few properties
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        props.put("my.bool", "true");
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, 100))
                .build();

        // -----------------------------------------------------------------
        // 1. Simple type conversion (Integer, Boolean)
        // -----------------------------------------------------------------
        int intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals(42, intValue);

        boolean boolValue = config.getValue("my.bool", Converters.BOOLEAN);
        assertTrue(boolValue);

        // -----------------------------------------------------------------
        // 2. Direct ConfigValue conversion
        // -----------------------------------------------------------------
        ConfigValue cv = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(cv);
        assertEquals("42", cv.getValue());

        // -----------------------------------------------------------------
        // 3. Optional conversion for a regular type
        // -----------------------------------------------------------------
        Optional<Integer> optInt = config.getValue("my.int", Converters.optional(Converters.INTEGER));
        assertTrue(optInt.isPresent());
        assertEquals(Integer.valueOf(42), optInt.get());

        // -----------------------------------------------------------------
        // 4. Optional conversion when the delegate is CONFIG_VALUE_CONVERTER
        // -----------------------------------------------------------------
        Optional<ConfigValue> optCv = config.getValue("my.int", Converters.optional(Converters.CONFIG_VALUE_CONVERTER));
        assertTrue(optCv.isPresent());
        assertEquals("42", optCv.get().getValue());

        // -----------------------------------------------------------------
        // 5. Missing property should throw NoSuchElementException
        // -----------------------------------------------------------------
        try {
            config.getValue("missing.prop", Converters.STRING);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
