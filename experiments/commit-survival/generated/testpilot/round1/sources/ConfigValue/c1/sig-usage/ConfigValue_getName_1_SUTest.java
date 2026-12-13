package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Build a ConfigValue instance with a known name
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.test.property")
                .withValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .build();

        // Verify that getName() returns the name we supplied
        assertEquals("my.test.property", configValue.getName());
    }
}
