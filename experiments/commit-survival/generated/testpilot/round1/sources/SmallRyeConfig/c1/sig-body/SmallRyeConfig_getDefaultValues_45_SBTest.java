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
                .withDefaultValue("test.key", "testValue")
                .build();

        // Retrieve the default values ConfigSource
        ConfigSource defaultValues = config.getDefaultValues();

        // Verify that the ConfigSource is present
        assertNotNull("Default values ConfigSource should not be null", defaultValues);

        // Verify that the default value we set is available through the ConfigSource
        String retrieved = defaultValues.getValue("test.key");
        assertEquals("The default value should match the one configured", "testValue", retrieved);
    }
}
