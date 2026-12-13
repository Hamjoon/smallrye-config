package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_STest {

    @Test
    public void testGetSourceName() {
        // Arrange: create a ConfigValue with a known source name using the builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Act: retrieve the source name
        String sourceName = configValue.getSourceName();

        // Assert: the source name matches the one supplied at construction
        assertEquals("mySource", sourceName);
    }
}
