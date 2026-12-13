package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_STest {

    @Test
    public void testDiscoverConverters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        List<Converter<?>> converters = builder.discoverConverters();

        // Basic sanity checks
        assertNotNull("discoverConverters() must not return null", converters);
        assertFalse("discoverConverters() must return at least one converter", converters.isEmpty());

        // Verify that a built‑in Integer converter is present
        boolean hasIntegerConverter = converters.stream().anyMatch(c -> {
            try {
                Object result = c.convert("123");
                return result instanceof Integer && ((Integer) result).intValue() == 123;
            } catch (Exception e) {
                // If conversion throws, this converter is not suitable for the test
                return false;
            }
        });

        assertTrue("The list of discovered converters should contain an Integer converter", hasIntegerConverter);
    }
}
