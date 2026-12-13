package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_SBTest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Arrange: create a ConfigValue with a known source ordinal
        int expectedOrdinal = 250;
        ConfigValue configValue = ConfigValue.builder()
                .withName("example.property")          // name
                .withValue("exampleValue")              // value
                .withConfigSourceName("exampleSource") // source name
                .withConfigSourceOrdinal(expectedOrdinal) // source ordinal
                .build();

        // Act: retrieve the ordinal from the ConfigValue
        int actualOrdinal = configValue.getConfigSourceOrdinal();

        // Assert: the returned ordinal matches the one supplied at construction
        assertEquals("Config source ordinal should be the value provided at construction",
                expectedOrdinal, actualOrdinal);
    }
}
