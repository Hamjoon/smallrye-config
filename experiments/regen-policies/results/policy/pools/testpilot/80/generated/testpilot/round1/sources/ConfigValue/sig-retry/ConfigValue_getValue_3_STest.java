package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Normal case – value is present
        ConfigValue withValue = ConfigValue.builder()
                .withName("test.key")          // name
                .withValue("expectedValue")    // value
                .withRawValue("rawValue")      // raw value
                .withSourceOrdinal(100)        // source ordinal
                .withSourceName("testSource")  // source name
                .build();

        assertEquals("expectedValue", withValue.getValue());

        // Edge case – value is null (e.g., property defined without a value)
        ConfigValue withNull = ConfigValue.builder()
                .withName("null.key")
                .withValue(null)               // value
                .withRawValue(null)            // raw value
                .withSourceOrdinal(200)
                .withSourceName("nullSource")
                .build();

        assertNull(withNull.getValue());
    }
}
