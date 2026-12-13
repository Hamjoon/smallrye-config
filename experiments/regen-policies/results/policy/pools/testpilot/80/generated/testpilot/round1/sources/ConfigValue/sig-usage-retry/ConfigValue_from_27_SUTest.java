package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_from_27_SUTest {

    @Test
    public void testFrom() {
        // Build a ConfigValue with only the mandatory fields
        ConfigValue.ConfigValueBuilder builder = ConfigValue.from()
                .withName("my.prop")
                .withValue("123");
        ConfigValue cvDefault = builder.build();

        assertEquals("my.prop", cvDefault.getName());
        assertEquals("123", cvDefault.getValue());
        assertNull(cvDefault.getConfigSourceName());
        assertEquals(0, cvDefault.getConfigSourceOrdinal());

        // Build a ConfigValue and explicitly set source name and ordinal
        ConfigValue cv = ConfigValue.from()
                .withName("other.prop")
                .withValue("abc")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .build();

        assertEquals("other.prop", cv.getName());
        assertEquals("abc", cv.getValue());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(200, cv.getConfigSourceOrdinal());
    }
}
