package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#requireConverter(Class)}.
 */
public class SmallRyeConfig_requireConverter_41_SBTest {

    /** Simple type that has no built‑in converter. */
    static class Dummy {}

    @Test
    public void testRequireConverter() {
        // Build a config that includes the default sources and the discovered converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // --------------------------------------------------------------------
        // 1. A converter that is known to exist (Integer) should be returned
        // --------------------------------------------------------------------
        Converter<Integer> intConverter = config.requireConverter(Integer.class);
        assertNotNull("Converter for Integer must not be null", intConverter);
        assertEquals("Converter must correctly convert a String to Integer",
                Integer.valueOf(123), intConverter.convert("123"));

        // --------------------------------------------------------------------
        // 2. Requesting a converter for a type without a registered converter
        //    must throw a ConfigException with a helpful message.
        // --------------------------------------------------------------------
        try {
            config.requireConverter(Dummy.class);
            fail("Expected ConfigException because no converter is registered for Dummy");
        } catch (ConfigException e) {
            // The message should contain the class name of the missing type
            assertThat(e.getMessage(), Matchers.containsString(Dummy.class.getName()));
        }
    }
}
