package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_convert_44_STest {

    // Simple enum used for a custom conversion test
    private enum Color {
        RED, GREEN, BLUE
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with the default sources and discovered converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredConverters()
                .build();

        // ----- Standard conversions -------------------------------------------------
        // String -> Integer
        Integer intValue = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // String -> Boolean
        Boolean boolValue = config.convert("true", Boolean.class);
        assertTrue(boolValue);

        // ----- Enum conversion (uses the built‑in Enum converter) ------------------
        Color colorValue = config.convert("GREEN", Color.class);
        assertEquals(Color.GREEN, colorValue);

        // ----- Invalid conversion should result in IllegalArgumentException -----------
        try {
            config.convert("not-a-number", Integer.class);
            fail("Expected IllegalArgumentException for invalid integer conversion");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
