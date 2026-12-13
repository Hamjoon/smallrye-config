package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValue_getLocation_12_STest {

    @Test
    public void testGetLocation() {
        // Prepare a mock ConfigSource – its details are irrelevant for this test
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        // 1. ConfigValue with an explicit location
        String expectedLocation = "application.properties:10";
        ConfigValue withLocation = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSource(mockSource)
                .withLocation(expectedLocation)
                .build();

        assertEquals("The location should be the one supplied to the builder",
                expectedLocation, withLocation.getLocation());

        // 2. ConfigValue without a location (should return null)
        ConfigValue withoutLocation = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .withConfigSource(mockSource)
                .build();

        assertNull("When no location is set, getLocation() must return null",
                withoutLocation.getLocation());
    }
}
