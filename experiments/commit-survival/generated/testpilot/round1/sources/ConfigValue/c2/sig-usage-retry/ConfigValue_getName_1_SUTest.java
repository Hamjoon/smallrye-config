package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SUTest {

    @Test
    public void testGetName() {
        final String expectedName = "my.test.property";

        // Build a ConfigValue instance using the provided builder API.
        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        assertEquals("ConfigValue#getName() should return the configured name",
                expectedName, configValue.getName());
    }
}
