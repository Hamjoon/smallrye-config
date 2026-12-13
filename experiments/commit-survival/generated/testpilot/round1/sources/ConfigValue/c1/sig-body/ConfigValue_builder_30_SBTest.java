package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_builder_30_SBTest {

    @Test
    public void testBuilder() {
        // Build a ConfigValue using the fluent builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("finalValue")
                .withRawValue("rawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(450)
                .build();

        // Verify that all properties have been correctly transferred from the builder to the ConfigValue instance
        assertEquals("my.prop", configValue.getName());
        assertEquals("finalValue", configValue.getValue());
        assertEquals("rawValue", configValue.getRawValue());
        assertEquals("mySource", configValue.getSourceName());
        assertEquals(450, configValue.getSourceOrdinal());
    }
}
