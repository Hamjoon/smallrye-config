package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_40_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Arrange: create a map with a single default property
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.test.key", "defaultValue");

        // Build a SmallRyeConfig instance that includes the default values source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultValues(defaults)
                .build();

        // Act: retrieve the default values config source
        ConfigSource defaultValuesSource = config.getDefaultValues();

        // Assert: the source is present and contains the expected entry
        assertNotNull("Default values source should not be null", defaultValuesSource);
        assertEquals("defaultValue", defaultValuesSource.getValue("my.test.key"));
        // A key that was not defined should return null
        assertNull(defaultValuesSource.getValue("non.existent.key"));
    }
}
