package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_47_STest {

    // A simple type that has no built‑in converter
    static class Dummy {}

    @Test
    public void testGetConverterOrNull() {
        // Build a SmallRyeConfig instance with the default sources and discovered converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Verify that a known type (Integer) returns a non‑null converter and works correctly
        Converter<Integer> intConverter = config.getConverterOrNull(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        assertEquals("Converter should correctly parse the string", Integer.valueOf(123), intConverter.convert("123"));

        // 2. Verify that an unknown type (Dummy) returns null
        Converter<Dummy> dummyConverter = config.getConverterOrNull(Dummy.class);
        assertNull("Converter for Dummy should be null because no converter is registered", dummyConverter);
    }
}
