package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_STest {

    @Test
    public void testGetLocation() throws Exception {
        // ConfigValue with an explicit location – set via reflection because the builder
        // does not expose a withLocation(...) method in the version under test.
        ConfigValue withLocation = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("myfile.properties")
                .withConfigSourceOrdinal(100)
                .build();

        // inject the location value directly into the private field
        Field locationField = withLocation.getClass().getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(withLocation, "myfile.properties:42");

        assertEquals("myfile.properties:42", withLocation.getLocation());

        // ConfigValue without a location should return null
        ConfigValue withoutLocation = ConfigValue.builder()
                .withName("other.prop")
                .withValue("456")
                .withConfigSourceName("otherfile.properties")
                .withConfigSourceOrdinal(200)
                .build();

        assertNull(withoutLocation.getLocation());
    }
}
