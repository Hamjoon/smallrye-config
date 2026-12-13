package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_45_STest {

    // a simple type for which no built‑in converter exists
    static class MyClass {
    }

    @Test
    public void testGetConverter() {
        // Build a config that discovers the default sources and the built‑in converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // ----- Integer converter -------------------------------------------------
        Optional<Converter<Integer>> intConvOpt = config.getConverter(Integer.class);
        assertTrue("Integer converter should be present", intConvOpt.isPresent());
        Converter<Integer> intConv = intConvOpt.get();
        assertEquals("Converter should parse integer strings", Integer.valueOf(123), intConv.convert("123"));

        // ----- Boolean converter -------------------------------------------------
        Optional<Converter<Boolean>> boolConvOpt = config.getConverter(Boolean.class);
        assertTrue("Boolean converter should be present", boolConvOpt.isPresent());
        Converter<Boolean> boolConv = boolConvOpt.get();
        assertEquals("Converter should parse boolean strings", Boolean.TRUE, boolConv.convert("true"));

        // ----- No converter for a custom type ------------------------------------
        Optional<Converter<MyClass>> myClassConvOpt = config.getConverter(MyClass.class);
        assertFalse("No converter should be found for MyClass", myClassConvOpt.isPresent());
    }
}
