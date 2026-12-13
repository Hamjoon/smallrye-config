package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_43_STest {

    @Test
    public void testGetDefaultValues() {
        // Arrange: create a config with a couple of default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultValue("my.prop", "value1")
                .addDefaultValue("another.prop", "42");

        SmallRyeConfig config = builder.build();

        // Act: retrieve the default values ConfigSource
        ConfigSource defaultSource = config.getDefaultValues();

        // Assert: the source is present and contains the expected entries
        assertNotNull("Default values ConfigSource should not be null", defaultSource);
        assertEquals("value1", defaultSource.getValue("my.prop"));
        assertEquals("42", defaultSource.getValue("another.prop"));

        // The default source should return null for unknown keys
        assertNull("Unknown key should return null", defaultSource.getValue("non.existent"));
    }
}
