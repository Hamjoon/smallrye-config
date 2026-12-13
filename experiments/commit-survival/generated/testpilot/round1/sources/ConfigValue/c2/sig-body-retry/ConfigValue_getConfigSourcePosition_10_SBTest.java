package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_SBTest {

    @Test
    public void testGetConfigSourcePosition() {
        int expectedPosition = 42;

        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(expectedPosition)
                .build();

        assertEquals("The config source position should match the value supplied to the builder",
                expectedPosition, configValue.getConfigSourcePosition());
    }
}
