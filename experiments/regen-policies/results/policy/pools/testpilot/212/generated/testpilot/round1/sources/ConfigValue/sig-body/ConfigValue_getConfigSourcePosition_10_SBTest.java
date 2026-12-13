package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_SBTest {

    @Test
    public void testGetConfigSourcePosition() {
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(7)
                .build();

        assertEquals("Config source position should match the value set via builder",
                7, configValue.getConfigSourcePosition());
    }
}
