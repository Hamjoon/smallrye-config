package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_STest {

    @Test
    public void testGetName() {
        String expectedName = "my.prop";

        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("ConfigValue#getName() should return the name supplied to the builder",
                expectedName, configValue.getName());
    }
}
