package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_STest {

    @Test
    public void testGetSourceName() {
        // Arrange: build a ConfigValue with a known source name
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Act: retrieve the source name
        String sourceName = configValue.getSourceName();

        // Assert: the returned source name matches the one we set
        assertEquals("mySource", sourceName);
        assertNotNull("Source name should never be null", sourceName);
    }
}
