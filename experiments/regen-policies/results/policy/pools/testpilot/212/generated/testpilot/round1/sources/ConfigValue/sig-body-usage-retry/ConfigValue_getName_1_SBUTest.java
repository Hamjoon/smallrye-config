package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBUTest {

    @Test
    public void testGetName() {
        String expectedName = "my.test.property";

        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue("someValue")
                .withConfigSourceName("mySource")      // corrected method name
                .withConfigSourceOrdinal(100)          // corrected method name
                .build();

        assertEquals("ConfigValue#getName should return the name set via builder",
                expectedName, configValue.getName());
    }
}
