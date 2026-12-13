package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_SBTest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Arrange: create a ConfigValue with a known source ordinal
        int expectedOrdinal = 777;
        ConfigValue configValue = ConfigValue.builder()
                .withName("sample.property")
                .withValue("sampleValue")
                .withConfigSourceOrdinal(expectedOrdinal)
                .build();

        // Act: retrieve the ordinal from the ConfigValue
        int actualOrdinal = configValue.getConfigSourceOrdinal();

        // Assert: the returned ordinal matches the one we set
        assertEquals("The config source ordinal should be the one supplied to the builder",
                expectedOrdinal, actualOrdinal);
    }
}
