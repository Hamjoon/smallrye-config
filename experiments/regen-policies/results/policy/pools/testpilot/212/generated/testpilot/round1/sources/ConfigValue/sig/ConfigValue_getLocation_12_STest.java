package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_STest {

    @Test
    public void testGetLocation() {
        // ConfigValue with an explicit location
        ConfigValue withLocation = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLocation("myLocation")
                .build();

        assertEquals("myLocation", withLocation.getLocation());

        // ConfigValue without a location (should return null)
        ConfigValue withoutLocation = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .withConfigSourceName("otherSource")
                .withConfigSourceOrdinal(200)
                .build();

        assertNull(withoutLocation.getLocation());
    }
}
