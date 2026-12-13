package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_STest {

    @Test
    public void testDiscoverConverters() {
        // Build a fresh SmallRyeConfigBuilder and invoke the package‑private discoverConverters method.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method is package‑private, but we are in the same package, so we can call it directly.
        List<Converter<?>> converters = builder.discoverConverters();

        // Basic sanity checks
        assertNotNull("discoverConverters() must not return null", converters);
        assertFalse("discoverConverters() should discover at least one converter", converters.isEmpty());

        // Verify that a Boolean converter is present by trying to convert the string "true".
        boolean booleanConverterFound = converters.stream().anyMatch(converter -> {
            try {
                Object result = converter.convert("true");
                return Boolean.TRUE.equals(result);
            } catch (Exception e) {
                // If the converter cannot handle the input, just ignore it.
                return false;
            }
        });

        assertTrue("A Boolean converter should be discovered", booleanConverterFound);
    }
}
