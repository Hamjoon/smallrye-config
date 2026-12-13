package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#requireConverter(Class)}.
 */
public class SmallRyeConfig_requireConverter_41_SBTest {

    // A simple type that has no built‑in converter.
    static class MyClass {
    }

    @Test
    public void testRequireConverter() {
        // Build a config with the default sources and discovered converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // -----------------------------------------------------------------
        // Positive case – a built‑in converter (e.g., Integer) must be found.
        // -----------------------------------------------------------------
        Converter<Integer> intConverter = config.requireConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        // Verify that the converter actually works.
        assertEquals("Converter should correctly parse the string \"5\"",
                Integer.valueOf(5), intConverter.convert("5"));

        // -----------------------------------------------------------------
        // Negative case – no converter registered for MyClass, an exception
        // must be thrown.
        // -----------------------------------------------------------------
        boolean exceptionThrown = false;
        try {
            config.requireConverter(MyClass.class);
        } catch (RuntimeException e) {
            exceptionThrown = true;
            // The message should contain the fully‑qualified class name.
            assertThat(e.getMessage(), Matchers.containsString(MyClass.class.getName()));
        }
        assertTrue("requireConverter should throw when no converter is registered", exceptionThrown);
    }
}
