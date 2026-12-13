package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_requireConverter_43_SBTest {

    // a type for which no converter is registered
    private static class NotSupported {
    }

    @Test
    public void testRequireConverter() {
        // Build a config that registers the default converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredConverters()
                .build();

        // -----------------------------------------------------------------
        // Positive case – a built‑in converter (String) must be present
        // -----------------------------------------------------------------
        Converter<String> stringConv = config.requireConverter(String.class);
        assertNotNull("Converter for String should not be null", stringConv);
        assertEquals("Converter should return the original value", "hello", stringConv.convert("hello"));

        // -----------------------------------------------------------------
        // Negative case – no converter registered for NotSupported
        // -----------------------------------------------------------------
        try {
            config.requireConverter(NotSupported.class);
            fail("Expected ConfigException because no converter is registered for NotSupported");
        } catch (ConfigException e) {
            // The message is produced by ConfigMessages.msg.noRegisteredConverter(...)
            // Verify that it mentions the missing type
            assertTrue("Exception message should contain the missing type name",
                    e.getMessage().contains(NotSupported.class.getName()));
        }
    }
}
