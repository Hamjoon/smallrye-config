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
                .withValue("123")
                .withConfigSourceName("myfile.properties")
                .withConfigSourceOrdinal(100)
                .withLocation("myfile.properties:42")
                .build();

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
