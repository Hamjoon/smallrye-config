package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_STest {

    @Test
    public void testDiscoverConverters() {
        // Build a config builder and ask it to discover converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<Converter<?>> converters = builder.discoverConverters();

        // Basic sanity checks
        assertNotNull("discoverConverters() must not return null", converters);
        assertFalse("discoverConverters() must return at least one converter", converters.isEmpty());

        // Verify that the built‑in Integer converter is present.
        // We do this by trying to convert the string "123" with each discovered
        // converter and checking whether any conversion yields the expected Integer.
        boolean integerConverterFound = false;
        for (Converter<?> converter : converters) {
            try {
                Object result = converter.convert("123");
                if (result instanceof Integer && ((Integer) result).intValue() == 123) {
                    integerConverterFound = true;
                    break;
                }
            } catch (Exception ignored) {
                // Some converters will reject the input – that's fine.
            }
        }

        assertTrue("The built‑in Integer converter should be discovered", integerConverterFound);
    }
}
