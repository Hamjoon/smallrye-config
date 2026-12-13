package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_45_STest {

    @Test
    public void testGetDefaultValues() {
        // Build a SmallRyeConfig instance with a couple of default values
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "default")
                .withDefaultValue("another.prop", "42")
                .build();

        // Retrieve the ConfigSource that holds the default values
        ConfigSource defaultSource = config.getDefaultValues();

        // Basic sanity checks
        assertNotNull("Default values ConfigSource should not be null", defaultSource);
        assertEquals("default", defaultSource.getValue("my.prop"));
        assertEquals("42", defaultSource.getValue("another.prop"));

        // The default source should report that it contains the expected keys
        assertTrue("Default source should contain 'my.prop'",
                defaultSource.getProperties().containsKey("my.prop"));
        assertTrue("Default source should contain 'another.prop'",
                defaultSource.getProperties().containsKey("another.prop"));
    }
}
