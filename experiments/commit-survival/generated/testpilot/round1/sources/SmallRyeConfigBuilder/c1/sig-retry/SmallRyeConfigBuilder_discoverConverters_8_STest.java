package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_STest {

    // Simple POJO used for a custom converter test
    public static class Dummy {
        final String value;

        Dummy(String value) {
            this.value = value;
        }
    }

    @Test
    public void testDiscoverConverters() {
        // Build a config builder and register a custom converter for Dummy
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverter(Dummy.class, 100, s -> new Dummy(s));

        // Discover all converters (package‑private method, accessible because the test is in the same package)
        List<Converter<?>> converters = builder.discoverConverters();

        // The list must not be empty – SmallRye ships with a number of built‑in converters
        assertFalse("discoverConverters() returned an empty list", converters.isEmpty());

        // Verify that the custom Dummy converter is present and works
        boolean dummyConverterFound = false;
        for (Converter<?> c : converters) {
            try {
                Object result = c.convert("test-value");
                if (result instanceof Dummy) {
                    dummyConverterFound = true;
                    // also verify the payload
                    assertEquals("test-value", ((Dummy) result).value);
                    break;
                }
            } catch (Exception ignored) {
                // some converters will throw IllegalArgumentException for unsupported types – ignore them
            }
        }
        assertTrue("Custom Dummy converter was not discovered", dummyConverterFound);

        // Verify that a built‑in Integer converter is also present and works
        boolean integerConverterFound = false;
        for (Converter<?> c : converters) {
            try {
                Object result = c.convert("42");
                if (result instanceof Integer) {
                    integerConverterFound = true;
                    assertEquals(Integer.valueOf(42), result);
                    break;
                }
            } catch (Exception ignored) {
            }
        }
        assertTrue("Built‑in Integer converter was not discovered", integerConverterFound);
    }
}
