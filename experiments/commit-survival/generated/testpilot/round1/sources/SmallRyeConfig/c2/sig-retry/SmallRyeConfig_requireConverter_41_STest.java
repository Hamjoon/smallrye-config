package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_requireConverter_41_STest {

    // a type for which no built‑in converter exists
    private static class Dummy {
    }

    @Test
    public void testRequireConverter() {
        // Build a SmallRyeConfig with the default sources and discovered converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // -----------------------------------------------------------------
        // 1. A known type (Integer) must return a non‑null converter that works
        // -----------------------------------------------------------------
        Converter<Integer> intConverter = config.requireConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        assertEquals("Converter should correctly parse the string", Integer.valueOf(42), intConverter.convert("42"));

        // -----------------------------------------------------------------
        // 2. An unknown type (Dummy) must cause an IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            config.requireConverter(Dummy.class);
            fail("Expected IllegalArgumentException because no converter is registered for Dummy");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing type
            assertThat(e.getMessage(), Matchers.containsString(Dummy.class.getName()));
        }
    }
}
