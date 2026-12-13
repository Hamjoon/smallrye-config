package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_STest {

    @Test
    public void testGetName() {
        // Build a ConfigValue instance with a known name
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.test.property")
                .withValue("someValue")
                .withRawValue("someRawValue")
                // source information is optional for this test; omitted to avoid
                // compilation issues with unavailable builder methods
                .build();

        // Verify that getName() returns the name we set
        assertEquals("my.test.property", configValue.getName());
    }
}
