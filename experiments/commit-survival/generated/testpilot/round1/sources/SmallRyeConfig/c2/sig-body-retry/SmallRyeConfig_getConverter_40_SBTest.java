package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_40_SBTest {

    // a simple custom type that has no built‑in converter
    private static class MyCustomType {
        private final String value;
        MyCustomType(String value) { this.value = value; }
    }

    @Test
    public void testGetConverter() {
        // Build a config that includes the default converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // sources are not needed for this test
                .addDiscoveredConverters()    // make sure built‑in converters are registered
                .build();

        // 1. Verify that a known type (Integer) has a converter
        Optional<Converter<Integer>> intConvOpt = config.getConverter(Integer.class);
        assertTrue("Converter for Integer should be present", intConvOpt.isPresent());
        Converter<Integer> intConv = intConvOpt.get();
        Integer intValue = intConv.convert("42");
        assertEquals("Converter should correctly parse integer strings", Integer.valueOf(42), intValue);

        // 2. Verify that an unknown/custom type returns an empty Optional
        Optional<Converter<MyCustomType>> customConvOpt = config.getConverter(MyCustomType.class);
        assertFalse("Converter for MyCustomType should NOT be present", customConvOpt.isPresent());
    }
}
