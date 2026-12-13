package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SUTest {

    @Test
    public void testGetLocation() {
        // Build a ConfigValue with a known location
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("testValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .withLocation("testLocation")
                .build();

        // Verify that getLocation() returns the location we set
        assertEquals("testLocation", configValue.getLocation());
    }
}
