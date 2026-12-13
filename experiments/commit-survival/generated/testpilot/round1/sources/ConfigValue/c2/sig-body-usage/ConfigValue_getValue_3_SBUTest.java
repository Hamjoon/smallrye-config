package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Normal case – a non‑null value should be returned unchanged
        ConfigValue cvWithValue = new ConfigValueImpl(
                "my.prop",          // name
                "hello",            // value
                "hello",            // raw value
                "mySource",         // source name
                100);               // source ordinal

        assertEquals("hello", cvWithValue.getValue());

        // Edge case – when the underlying value is null the getter must return null
        ConfigValue cvWithNull = new ConfigValueImpl(
                "my.prop.null",
                null,
                null,
                "mySource",
                200);

        assertNull(cvWithNull.getValue());
    }
}
