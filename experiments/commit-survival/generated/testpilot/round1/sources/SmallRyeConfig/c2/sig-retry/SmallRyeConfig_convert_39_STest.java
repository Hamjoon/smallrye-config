package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#convert(String, Class)}.
 */
public class SmallRyeConfig_convert_39_STest {

    @Test
    public void testConvert() {
        // Build a config instance with the default sources and discovered converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // --- Successful conversions -------------------------------------------------
        // Integer conversion
        Integer intValue = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // Boolean conversion (case‑insensitive)
        Boolean boolValue = config.convert("TrUe", Boolean.class);
        assertTrue(boolValue);

        // Duration conversion (using the built‑in java.time.Duration converter)
        java.time.Duration duration = config.convert("PT15M", java.time.Duration.class);
        assertEquals(java.time.Duration.ofMinutes(15), duration);

        // --- Failure conversion -----------------------------------------------------
        // Attempt to convert a non‑numeric string to Integer – should throw IllegalArgumentException
        try {
            config.convert("not-a-number", Integer.class);
            fail("Expected IllegalArgumentException for invalid integer conversion");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the target type (case‑insensitive)
            assertThat(e.getMessage().toLowerCase(), Matchers.containsString("integer"));
        }

        // Attempt to convert a null value – should return null (as per SmallRyeConfig contract)
        assertNull("Converting null should return null", config.convert(null, String.class));
    }
}
