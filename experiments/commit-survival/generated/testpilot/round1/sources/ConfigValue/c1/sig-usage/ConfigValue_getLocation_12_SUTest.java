package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SUTest {

    @Test
    public void testGetLocation() {
        // Build a ConfigValue with a known location
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withLocation("myLocation")
                .build();

        // Verify that getLocation() returns the location we set
        assertEquals("myLocation", configValue.getLocation());
    }
}
