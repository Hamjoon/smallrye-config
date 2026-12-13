package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigValue#getSourceName()}.
 */
public class ConfigValue_getSourceName_6_SBTest {

    @Test
    public void testGetSourceName() {
        // Build a ConfigValue with a known config source name
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // The source name should be the same as the config source name supplied above
        assertEquals("mySource", configValue.getSourceName());

        // Additionally, verify that the delegated method returns the same value
        assertEquals(configValue.getConfigSourceName(), configValue.getSourceName());
    }
}
