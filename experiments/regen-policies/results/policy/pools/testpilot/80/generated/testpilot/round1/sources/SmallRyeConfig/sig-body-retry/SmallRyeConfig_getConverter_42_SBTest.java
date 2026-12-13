package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter; // corrected import
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_42_SBTest {

    // a simple type for which no converter is registered
    static class MyClass {
    }

    @Test
    public void testGetConverter() {
        // Build a config that includes the default sources and the discovered converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Verify that a built‑in converter (e.g. Integer) is found
        Optional<Converter<Integer>> intConverterOpt = config.getConverter(Integer.class);
        assertTrue("Integer converter should be present", intConverterOpt.isPresent());

        Converter<Integer> intConverter = intConverterOpt.get();
        assertEquals("Converter should correctly parse the string", Integer.valueOf(123), intConverter.convert("123"));

        // 2. Verify that a converter for an unknown type is absent
        Optional<Converter<MyClass>> myClassConverterOpt = config.getConverter(MyClass.class);
        assertFalse("Converter for MyClass should not be present", myClassConverterOpt.isPresent());
    }
}
