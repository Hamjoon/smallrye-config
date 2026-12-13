package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceOrdinal_7_SBTest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange: build a ConfigValue with a known source ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("testValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(750)
                .build();

        // Act: retrieve the source ordinal
        int sourceOrdinal = configValue.getSourceOrdinal();

        // Assert: the returned ordinal matches the one we set
        assertEquals("The source ordinal should match the configured value", 750, sourceOrdinal);
    }
}
