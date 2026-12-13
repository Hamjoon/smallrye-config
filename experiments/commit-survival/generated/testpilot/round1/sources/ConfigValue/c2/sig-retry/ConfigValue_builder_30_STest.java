package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_builder_30_STest {

    @Test
    public void testBuilder() {
        // Build a ConfigValue with all properties set
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                // the builder in the current SmallRye Config version uses `withSource`
                // to set the source name
                .withSource("mySource")
                .withSourceOrdinal(123)
                .withProfile("dev")
                .build();

        // Verify that each property was correctly transferred to the ConfigValue instance
        assertEquals("my.prop", cv.getName());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertEquals("mySource", cv.getSourceName());
        assertEquals(123, cv.getSourceOrdinal());
        assertEquals("dev", cv.getProfile());

        // Build a ConfigValue without setting any optional fields – they should be null / 0
        ConfigValue empty = ConfigValue.builder().build();

        assertNull(empty.getName());
        assertNull(empty.getValue());
        assertNull(empty.getRawValue());
        assertNull(empty.getSourceName());
        assertEquals(0, empty.getSourceOrdinal());
        assertNull(empty.getProfile());
    }
}
