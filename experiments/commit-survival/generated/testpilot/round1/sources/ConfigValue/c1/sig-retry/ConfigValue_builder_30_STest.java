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
                .withValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(123)
                .build();

        // Verify that the built instance contains the expected data
        assertEquals("my.prop", cv.getName());
        assertEquals("myValue", cv.getValue());
        assertEquals("mySource", cv.getSourceName());
        assertEquals(123, cv.getSourceOrdinal());

        // Build a second ConfigValue to ensure the builder can be reused independently
        ConfigValue cv2 = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .withSourceName("otherSource")
                .withSourceOrdinal(456)
                .build();

        assertEquals("other.prop", cv2.getName());
        assertEquals("otherValue", cv2.getValue());
        assertEquals("otherSource", cv2.getSourceName());
        assertEquals(456, cv2.getSourceOrdinal());
    }
}
