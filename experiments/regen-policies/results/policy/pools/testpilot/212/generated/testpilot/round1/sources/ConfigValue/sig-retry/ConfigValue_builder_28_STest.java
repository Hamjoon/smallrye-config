package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_builder_28_STest {

    @Test
    public void testBuilder() {
        // Build a ConfigValue using the fluent builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("resolvedValue")
                .withRawValue("rawValue")
                // the builder method for the source name is `withSource` in this version
                .withSource("mySource")
                .withSourceOrdinal(450)
                .build();

        // Verify that all properties have been transferred correctly
        assertEquals("my.prop", configValue.getName());
        assertEquals("resolvedValue", configValue.getValue());
        assertEquals("rawValue", configValue.getRawValue());
        assertEquals("mySource", configValue.getSourceName());
        assertEquals(450, configValue.getSourceOrdinal());
    }
}
