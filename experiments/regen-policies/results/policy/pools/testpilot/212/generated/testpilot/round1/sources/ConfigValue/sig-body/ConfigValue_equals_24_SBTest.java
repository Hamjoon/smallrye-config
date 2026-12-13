package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_24_SBTest {

    @Test
    public void testEquals() {
        // two identical ConfigValue instances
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

        // reflexive
        assertTrue(cv1.equals(cv1));
        // symmetric and logical equality
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // comparison with null
        assertFalse(cv1.equals(null));

        // comparison with a different type
        assertFalse(cv1.equals("some string"));

        // a ConfigValue that differs in one field (value)
        ConfigValue cv3 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("different")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        assertFalse(cv1.equals(cv3));
    }
}
