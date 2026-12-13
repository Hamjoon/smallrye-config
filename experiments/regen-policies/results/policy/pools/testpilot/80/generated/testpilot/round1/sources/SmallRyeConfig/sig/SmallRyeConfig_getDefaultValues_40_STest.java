package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_40_STest {

    @Test
    public void testGetDefaultValues() {
        // Build a SmallRyeConfig with a couple of default values
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultValue("my.prop", "default")
                .addDefaultValue("another.prop", "42")
                .build();

        // Retrieve the default‑values ConfigSource
        ConfigSource defaultSource = config.getDefaultValues();

        // Basic sanity checks
        assertNotNull("Default values ConfigSource should not be null", defaultSource);
        assertEquals("Default Values", defaultSource.getName());

        // Verify that the default values are present in the ConfigSource
        assertEquals("default", defaultSource.getValue("my.prop"));
        assertEquals("42", defaultSource.getValue("another.prop"));

        // A key that was not defined should return null
        assertNull("Undefined key should return null", defaultSource.getValue("missing.prop"));

        // The config itself should resolve the defaults when no other source overrides them
        assertEquals("default", config.getValue("my.prop", String.class));
        assertEquals(Integer.valueOf(42), config.getValue("another.prop", Integer.class));
    }
}
