package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceOrdinal_7_STest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange: create a ConfigValue with a known source ordinal using the builder API
        int expectedOrdinal = 250;
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(expectedOrdinal)
                .build();

        // Act: retrieve the source ordinal
        int actualOrdinal = configValue.getSourceOrdinal();

        // Assert: the retrieved ordinal matches the one supplied at construction
        assertEquals("Source ordinal should be the value provided to the builder",
                expectedOrdinal, actualOrdinal);
    }
}
