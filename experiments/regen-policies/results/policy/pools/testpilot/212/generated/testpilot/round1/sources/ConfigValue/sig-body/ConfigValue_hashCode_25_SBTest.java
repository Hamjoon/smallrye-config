package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_hashCode_25_SBTest {

    @Test
    public void testHashCode() {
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

        // Objects with identical state must have identical hash codes
        assertEquals(cv1.hashCode(), cv2.hashCode());

        ConfigValue cv3 = ConfigValue.builder()
                .withName("other.prop") // different name
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        // Changing a field should (very likely) change the hash code
        assertNotEquals(cv1.hashCode(), cv3.hashCode());
    }
}
