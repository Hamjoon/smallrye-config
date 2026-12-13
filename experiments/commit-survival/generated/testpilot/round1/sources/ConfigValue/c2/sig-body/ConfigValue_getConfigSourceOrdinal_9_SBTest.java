package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_SBTest {

    @Test
    public void testGetConfigSourceOrdinal() {
        int expectedOrdinal = 123;

        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("testValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(expectedOrdinal)
                .build();

        assertEquals("The config source ordinal should match the value set in the builder",
                expectedOrdinal, configValue.getConfigSourceOrdinal());
    }
}
