package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceOrdinal_7_STest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange: build a ConfigValue with a known source ordinal
        int expectedOrdinal = 42;
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("someValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(expectedOrdinal)
                .build();

        // Act: retrieve the source ordinal
        int actualOrdinal = configValue.getSourceOrdinal();

        // Assert: the retrieved ordinal matches the one we set
        assertEquals("The source ordinal should be the value supplied to the builder",
                expectedOrdinal, actualOrdinal);
    }
}
