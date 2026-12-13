package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_17_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source with a few properties
        Map<String, String> props = new HashMap<>();
        props.put("my.string", "hello");
        props.put("my.int", "42");
        props.put("my.bool", "true");
        props.put("my.duration", "5M"); // 5 minutes

        // Use the constructor that accepts a Map and a name (ordinal defaults to 100)
        PropertiesConfigSource source = new PropertiesConfigSource(props, "test-source");

        // Build the SmallRyeConfig instance using only the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Simple String conversion
        String stringValue = config.getValue("my.string", String.class);
        assertEquals("hello", stringValue);

        // 2. Primitive int conversion
        int intValue = config.getValue("my.int", int.class);
        assertEquals(42, intValue);

        // 3. Wrapper Integer conversion
        Integer integerValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), integerValue);

        // 4. Primitive boolean conversion
        boolean boolValue = config.getValue("my.bool", boolean.class);
        assertTrue(boolValue);

        // 5. java.time.Duration conversion (5 minutes)
        Duration durationValue = config.getValue("my.duration", Duration.class);
        assertEquals(Duration.ofMinutes(5), durationValue);

        // 6. Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("non.existent", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
