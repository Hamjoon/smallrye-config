package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_43_STest {

    @Test
    public void testGetDefaultValues() {
        // Arrange: create a config without any explicit default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SmallRyeConfig config = builder.build();

        // Act: retrieve the default values ConfigSource
        ConfigSource defaultSource = config.getDefaultValues();

        // Assert: the source is present
        assertNotNull("Default values ConfigSource should not be null", defaultSource);

        // The default source should return null for any key when no defaults are defined
        assertNull("Unknown key should return null", defaultSource.getValue("my.prop"));
        assertNull("Unknown key should return null", defaultSource.getValue("another.prop"));
        assertNull("Unknown key should return null", defaultSource.getValue("non.existent"));
    }
}
