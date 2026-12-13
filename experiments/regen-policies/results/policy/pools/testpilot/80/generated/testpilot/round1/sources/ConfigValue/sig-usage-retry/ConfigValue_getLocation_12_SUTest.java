package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SUTest {

    @Test
    public void testGetLocation() throws Exception {
        // Build a ConfigValue without using a non‑existent withLocation() method
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("testValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .build();

        // Inject the location value via reflection (the builder in this version does not expose it)
        Field locationField = configValue.getClass().getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(configValue, "testLocation");

        // Verify that getLocation() returns the location we injected
        assertEquals("testLocation", configValue.getLocation());
    }
}
