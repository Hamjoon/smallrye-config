package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_builder_28_SBTest {

    @Test
    public void testBuilder() {
        // Build a ConfigValue using the builder and set all known properties
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("rawValue")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourceClassName("my.SourceClass")
                .build();

        // Verify that the built ConfigValue contains the values we supplied
        assertNotNull("ConfigValue must not be null", configValue);
        assertEquals("my.name", configValue.getName());
        assertEquals("myValue", configValue.getValue());
        assertEquals("rawValue", configValue.getRawValue());
        assertEquals("dev", configValue.getProfile());
        assertEquals("mySource", configValue.getConfigSourceName());
        assertEquals(100, configValue.getConfigSourceOrdinal());
        assertEquals("my.SourceClass", configValue.getConfigSourceClassName());
    }
}
