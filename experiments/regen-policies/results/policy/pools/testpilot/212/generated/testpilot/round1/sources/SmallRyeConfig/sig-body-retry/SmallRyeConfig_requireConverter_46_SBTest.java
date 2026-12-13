package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.spi.Converter;
import io.smallrye.config.spi.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_requireConverter_46_SBTest {

    @Test
    public void testRequireConverter() {
        // Build a SmallRyeConfig instance with the default (built‑in) converters
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // --------------------------------------------------------------------
        // Positive case – a built‑in converter (Integer) must be returned
        // --------------------------------------------------------------------
        Converter<Integer> intConverter = config.requireConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        // Verify that the converter actually works
        Integer converted = intConverter.convert("42");
        assertEquals(Integer.valueOf(42), converted);
        // Also check that the returned converter is the same instance that
        // getConverterOrNull would return (i.e. cached)
        assertSame(intConverter, config.requireConverter(Integer.class));

        // --------------------------------------------------------------------
        // Negative case – no converter registered for a custom type
        // --------------------------------------------------------------------
        class Dummy {}

        try {
            config.requireConverter(Dummy.class);
            fail("Expected ConfigException because no converter is registered for Dummy");
        } catch (ConfigException e) {
            // The message should contain the class name of the missing type
            assertThat(e.getMessage(), Matchers.containsString(Dummy.class.getName()));
        }
    }
}
