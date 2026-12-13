package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_hashCode_25_SBTest {

    @Test
    public void testHashCode() {
        // Two ConfigValue instances with identical state must have the same hash code
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        assertEquals("Hash codes should be equal for identical ConfigValue objects", cv1.hashCode(), cv2.hashCode());

        // A ConfigValue that differs in at least one field should (very likely) have a different hash code
        ConfigValue cv3 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("different") // different value
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        assertNotEquals("Hash codes should differ when ConfigValue state differs", cv1.hashCode(), cv3.hashCode());
    }
}
