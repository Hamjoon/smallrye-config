package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_builder_28_SBTest {

    @Test
    public void testBuilder() {
        // Build a ConfigValue with all properties set
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Verify that each property was correctly transferred to the built ConfigValue
        assertEquals("my.prop", configValue.getName());
        assertEquals("123", configValue.getValue());
        assertEquals("mySource", configValue.getConfigSourceName());
        assertEquals(100, configValue.getConfigSourceOrdinal());
        assertEquals("dev", configValue.getProfile());

        // Verify that a second builder call creates a distinct instance
        ConfigValue another = ConfigValue.builder()
                .withName("other.prop")
                .withValue("456")
                .build();

        assertNotSame(configValue, another);
        assertEquals("other.prop", another.getName());
        assertEquals("456", another.getValue());
        // The optional fields that were not set should be null / zero as per the implementation
        assertNull(another.getConfigSourceName());
        assertEquals(0, another.getConfigSourceOrdinal());
        assertNull(another.getProfile());
    }
}
