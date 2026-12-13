package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Normal case – value is present
        ConfigValue withValue = new ConfigValueImpl(
                "test.key",          // name
                "expectedValue",    // value
                "rawValue",         // raw value
                100,                // source ordinal
                "testSource");      // source name

        assertEquals("expectedValue", withValue.getValue());

        // Edge case – value is null (e.g., property defined without a value)
        ConfigValue withNull = new ConfigValueImpl(
                "null.key",
                null,               // value
                null,               // raw value
                200,
                "nullSource");

        assertNull(withNull.getValue());
    }
}
