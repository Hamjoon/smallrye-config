package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceOrdinal_7_STest {

    @Test
    public void testGetSourceOrdinal() {
        int expectedOrdinal = 123;

        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(expectedOrdinal)
                .build();

        assertEquals("The source ordinal should match the value set via the builder",
                expectedOrdinal, configValue.getSourceOrdinal());
    }
}
