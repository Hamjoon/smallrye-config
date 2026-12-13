package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_STest {

    @Test
    public void testGetLocation() throws Exception {
        // ConfigValue with an explicit location (set via reflection because the builder does not expose it)
        ConfigValue withLocation = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // Inject the location value directly into the built instance
        Field locationField = withLocation.getClass().getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(withLocation, "myLocation");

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
