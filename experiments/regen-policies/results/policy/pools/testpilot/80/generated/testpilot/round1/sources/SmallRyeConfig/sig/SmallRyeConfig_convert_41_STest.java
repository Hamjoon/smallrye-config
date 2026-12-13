package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_convert_41_STest {

    private enum MyEnum { FOO, BAR }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance that has the default converters registered.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDiscoveredConverters() // registers built‑in converters (Integer, Boolean, Enum, …)
                .build();

        // Integer conversion
        Integer intValue = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intValue);

        // Boolean conversion (case‑insensitive)
        Boolean boolValue = config.convert("TrUe", Boolean.class);
        assertEquals(Boolean.TRUE, boolValue);

        // Enum conversion
        MyEnum enumValue = config.convert("FOO", MyEnum.class);
        assertEquals(MyEnum.FOO, enumValue);

        // Verify that a null value returns null for reference types
        String nullString = config.convert(null, String.class);
        assertNull(nullString);
    }
}
