package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SUTest {

    @Test
    public void testGetLocation() {
        // ConfigValue with an explicit location
        ConfigValue withLocation = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("application.properties")
                .build();

        assertEquals("application.properties", withLocation.getLocation());

        // ConfigValue without a location (should be null)
        ConfigValue withoutLocation = ConfigValue.builder()
                .withName("other.prop")
                .withValue("456")
                .build();

        assertNull(withoutLocation.getLocation());
    }
}
