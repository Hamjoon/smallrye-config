package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_requireConverter_43_STest {

    // a type for which no built‑in converter exists
    private static class Unconvertible {
    }

    @Test
    public void testRequireConverter() {
        // Build a config that discovers the built‑in converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDiscoveredConverters()
                .build();

        // ----- happy path: Integer converter -----
        Converter<Integer> intConv = config.requireConverter(Integer.class);
        assertNotNull("Integer converter should not be null", intConv);
        assertEquals("Converter should parse integer strings", Integer.valueOf(123), intConv.convert("123"));

        // ----- happy path: Boolean converter -----
        Converter<Boolean> boolConv = config.requireConverter(Boolean.class);
        assertNotNull("Boolean converter should not be null", boolConv);
        assertEquals("Converter should parse boolean strings (true)", Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Converter should parse boolean strings (false)", Boolean.FALSE, boolConv.convert("false"));

        // ----- error path: no converter available -----
        try {
            config.requireConverter(Unconvertible.class);
            fail("requireConverter should throw IllegalArgumentException for an unknown type");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
