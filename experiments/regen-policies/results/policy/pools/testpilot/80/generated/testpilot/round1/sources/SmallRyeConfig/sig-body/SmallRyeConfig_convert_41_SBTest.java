package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_41_SBTest {

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with the default converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDiscoveredConverters()   // registers the built‑in converters (Integer, Boolean, etc.)
                .build();

        // 1. Normal conversion – String to Integer
        Integer intValue = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Normal conversion – String to Boolean
        Boolean boolValue = config.convert("true", Boolean.class);
        assertTrue(boolValue);

        // 3. Null input should yield null (no conversion performed)
        String nullResult = config.convert(null, String.class);
        assertNull(nullResult);

        // 4. Attempt to convert to a type without a registered converter should fail
        try {
            config.convert("2023-01-01", LocalDate.class);
            fail("Expected IllegalArgumentException because no converter for LocalDate is registered");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
