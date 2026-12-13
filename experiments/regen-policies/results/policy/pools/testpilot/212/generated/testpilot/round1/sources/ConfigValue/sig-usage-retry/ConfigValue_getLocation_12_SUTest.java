package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SUTest {

    @Test
    public void testGetLocation() {
        // Build a ConfigValue with a known source name and ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(42)
                .build();

        // The location string is defined as "<sourceName> (<sourceOrdinal>)"
        String expectedLocation = "mySource (42)";
        assertEquals(expectedLocation, configValue.getLocation());
    }
}
