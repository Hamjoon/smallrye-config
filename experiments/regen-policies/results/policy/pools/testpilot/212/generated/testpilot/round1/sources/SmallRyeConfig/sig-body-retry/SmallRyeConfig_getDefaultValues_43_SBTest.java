package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_43_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Build a SmallRyeConfig with a known default value
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValue("test.prop", "defaultValue")
                .build();

        // Retrieve the DefaultValuesConfigSource via the public API
        ConfigSource defaultValues = config.getDefaultValues();

        // Basic sanity checks
        assertNotNull("Default values ConfigSource should not be null", defaultValues);
        assertEquals("Default values ConfigSource should contain the default property",
                "defaultValue", defaultValues.getValue("test.prop"));
        // The name of the source is defined by SmallRye as "DefaultValuesConfigSource"
        assertEquals("DefaultValuesConfigSource", defaultValues.getName());
    }
}
