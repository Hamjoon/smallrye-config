package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_14_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory properties source
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        props.put("my.bool", "true");
        props.put("my.string", "hello");
        PropertiesConfigSource source = new PropertiesConfigSource(props, 100);

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Verify conversion to Integer
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // Verify conversion to Boolean
        Boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertEquals(Boolean.TRUE, boolValue);

        // Verify conversion to String (no conversion needed)
        String stringValue = config.getValue("my.string", String.class);
        assertEquals("hello", stringValue);

        // Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("missing.property", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
