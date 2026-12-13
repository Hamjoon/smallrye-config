package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter; // corrected import
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_40_STest {

    // A simple type that has no built‑in converter
    static class MyClass {}

    @Test
    public void testGetConverter() {
        // Build a config that discovers the standard converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDiscoveredConverters()
                .build();

        // 1️⃣ Verify that a built‑in converter for Integer is present and works
        Optional<Converter<Integer>> intConvOpt = config.getConverter(Integer.class);
        assertTrue("Integer converter should be present", intConvOpt.isPresent());
        Converter<Integer> intConv = intConvOpt.get();
        assertEquals("Converter should parse a numeric string", Integer.valueOf(123), intConv.convert("123"));

        // 2️⃣ Verify that no converter is found for a type without a registered converter
        Optional<Converter<MyClass>> myConvOpt = config.getConverter(MyClass.class);
        assertFalse("MyClass converter should not be present", myConvOpt.isPresent());
    }
}
