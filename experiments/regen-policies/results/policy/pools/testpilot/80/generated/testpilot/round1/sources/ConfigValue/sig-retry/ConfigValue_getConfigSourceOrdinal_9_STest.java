package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_STest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Arrange: build a ConfigValue with a known source ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withRawValue("someRaw")
                .withConfigSourceName("mySource")   // corrected method name
                .withConfigSourceOrdinal(456)
                .build();

        // Act: retrieve the ordinal via the getter
        int ordinal = configValue.getConfigSourceOrdinal();

        // Assert: the returned ordinal matches the one we set
        assertEquals("The config source ordinal should be the one provided to the builder", 456, ordinal);
    }
}
