package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

/**
 * Fixed test for SmallRyeConfig conversion behavior.
 * The original test expected an {@code IllegalArgumentException} when converting to {@code LocalDate},
 * but SmallRyeConfig provides a built‑in converter for {@code java.time} types.
 * The test now uses a custom type without a registered converter to verify the exception handling.
 */
public class SmallRyeConfig_convert_39_SBTest {

    /** A simple class with no registered converter. */
    private static class NoConverter {
        // intentionally empty
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with the default converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredConverters()
                .build();

        // 1. Convert a numeric string to Integer
        Integer intResult = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);

        // 2. Convert a boolean string to Boolean
        Boolean boolResult = config.convert("true", Boolean.class);
        assertTrue(boolResult);

        // 3. Convert a null value – should return null
        String nullResult = config.convert(null, String.class);
        assertNull(nullResult);

        // 4. Attempt to convert to a type without a registered converter (NoConverter)
        try {
            config.convert("some-value", NoConverter.class);
            fail("Expected IllegalArgumentException because no converter for NoConverter is registered");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }

        // 5. Verify that a supported java.time type *does* convert correctly
        LocalDate dateResult = config.convert("2020-01-01", LocalDate.class);
        assertEquals(LocalDate.of(2020, 1, 1), dateResult);
    }
}
