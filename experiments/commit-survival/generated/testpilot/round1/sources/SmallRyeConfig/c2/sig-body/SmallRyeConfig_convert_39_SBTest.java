package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

public class SmallRyeConfig_convert_39_SBTest {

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

        // 4. Attempt to convert to a type without a registered converter (LocalDate)
        try {
            config.convert("2020-01-01", LocalDate.class);
            fail("Expected IllegalArgumentException because no converter for LocalDate is registered");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
