package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_45_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Build a SmallRyeConfig with a known default value
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValue("my.test.prop", "defaultValue")
                .build();

        // Retrieve the ConfigSource that holds the default values
        ConfigSource defaultSource = config.getDefaultValues();

        // The source must be non‑null
        assertNotNull("Default values ConfigSource should not be null", defaultSource);

        // It must contain the value we added via the builder
        assertEquals("defaultValue", defaultSource.getValue("my.test.prop"));

        // A property that was not defined as a default must return null
        assertNull("Non‑existent default property should return null",
                defaultSource.getValue("non.existent.prop"));
    }
}
