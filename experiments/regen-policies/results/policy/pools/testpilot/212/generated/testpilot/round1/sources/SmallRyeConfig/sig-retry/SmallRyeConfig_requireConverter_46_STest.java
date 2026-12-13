package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_requireConverter_46_STest {

    // a type for which SmallRye Config does not provide a built‑in converter
    private static class NoConverter {
    }

    @Test
    public void testRequireConverter() {
        // Build a config that discovers the default sources and converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Verify that a known converter (Integer) is returned and works correctly
        Converter<Integer> intConverter = config.requireConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        assertEquals("Converter should correctly parse integer strings",
                Integer.valueOf(42), intConverter.convert("42"));

        // 2. Verify that requesting a converter for an unknown type throws IllegalArgumentException
        try {
            config.requireConverter(NoConverter.class);
            fail("requireConverter should throw IllegalArgumentException for unknown type");
        } catch (IllegalArgumentException expected) {
            // The exception message should contain the name of the missing type
            assertTrue("Exception message should mention the missing type",
                    expected.getMessage().contains(NoConverter.class.getName()));
        }
    }
}
