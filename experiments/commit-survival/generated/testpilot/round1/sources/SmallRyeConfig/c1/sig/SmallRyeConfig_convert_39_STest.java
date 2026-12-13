package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;

/**
 * Tests for {@link SmallRyeConfig#convert(String, Class)}.
 */
public class SmallRyeConfig_convert_39_STest {

    @Test
    public void testConvert() {
        // Build a minimal config – the default builder registers all built‑in converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // 1. Simple numeric conversion
        Integer intValue = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Boolean conversion (case‑insensitive)
        Boolean boolValue = config.convert("TrUe", Boolean.class);
        assertTrue(boolValue);

        // 3. Duration conversion using ISO‑8601 format
        Duration durationValue = config.convert("PT15M30S", Duration.class);
        assertEquals(Duration.ofMinutes(15).plusSeconds(30), durationValue);

        // 4. Enum conversion – use a small enum defined locally
        enum Color { RED, GREEN, BLUE }
        Color enumValue = config.convert("green", Color.class);
        assertEquals(Color.GREEN, enumValue);

        // 5. Conversion of a comma‑separated list to an array (String[])
        String[] arrayValue = config.convert("a,b,c", String[].class);
        assertArrayEquals(new String[] { "a", "b", "c" }, arrayValue);
    }
}
