package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;   // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_15_SUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig instance with a simple in‑memory source
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("int.prop", "42");
        props.put("bool.prop", "true");
        props.put("bad.int", "not-a-number");
        ConfigSource source = new PropertiesConfigSource(props, 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 2. Successful conversions using built‑in Converters
        // -----------------------------------------------------------------
        Integer intValue = config.getValue("int.prop", Converters::toInt);
        assertEquals(Integer.valueOf(42), intValue);

        Boolean boolValue = config.getValue("bool.prop", Converters::toBoolean);
        assertEquals(Boolean.TRUE, boolValue);

        // -----------------------------------------------------------------
        // 3. Using a custom identity converter for a plain String
        // -----------------------------------------------------------------
        String stringValue = config.getValue("int.prop", s -> s);
        assertEquals("42", stringValue);

        // -----------------------------------------------------------------
        // 4. Missing property – should throw NoSuchElementException
        // -----------------------------------------------------------------
        try {
            config.getValue("missing.prop", s -> s);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 5. Conversion failure – should propagate IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            config.getValue("bad.int", Converters::toInt);
            fail("Expected IllegalArgumentException for invalid integer conversion");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
