package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_42_STest {

    @Test
    public void testGetConverterOrNull() {
        // Build a config instance with the default sources and discovered converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Known type – Integer has a built‑in converter
        Converter<Integer> intConverter = config.getConverterOrNull(Integer.class);
        assertNotNull("Converter for Integer should be present", intConverter);
        assertEquals("Converter should correctly parse the string", Integer.valueOf(42), intConverter.convert("42"));

        // 2. Unknown type – a custom class without a registered converter should return null
        class Dummy {}
        Converter<Dummy> dummyConverter = config.getConverterOrNull(Dummy.class);
        assertNull("Converter for an unknown type should be null", dummyConverter);
    }
}
