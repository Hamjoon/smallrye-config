package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_STest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Arrange: build a ConfigValue with a known ordinal
        int expectedOrdinal = 123;
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withRawValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(expectedOrdinal)
                .build();

        // Act: retrieve the ordinal from the ConfigValue
        int actualOrdinal = configValue.getConfigSourceOrdinal();

        // Assert: the returned ordinal matches the one we set
        assertEquals("Config source ordinal should match the value supplied to the builder",
                expectedOrdinal, actualOrdinal);
    }
}
