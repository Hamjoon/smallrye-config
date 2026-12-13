package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_15_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        props.put("my.bool", "true");
        props.put("my.string", "hello");
        props.put("my.bad", "notanint");

        // Use the constructor that accepts a Map and a name (ordinal defaults to 100)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new PropertiesConfigSource(props, "test-source"))
                .build();

        // Successful conversions
        Integer intVal = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intVal);

        Boolean boolVal = config.getValue("my.bool", Boolean.class);
        assertEquals(Boolean.TRUE, boolVal);

        String strVal = config.getValue("my.string", String.class);
        assertEquals("hello", strVal);

        // Missing property should throw NoSuchElementException
        try {
            config.getValue("missing.prop", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Invalid conversion should throw IllegalArgumentException
        try {
            config.getValue("my.bad", Integer.class);
            fail("Expected IllegalArgumentException for invalid integer conversion");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
