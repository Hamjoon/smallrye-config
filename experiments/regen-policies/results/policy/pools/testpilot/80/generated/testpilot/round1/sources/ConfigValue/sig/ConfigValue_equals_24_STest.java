package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_equals_24_STest {

    @Test
    public void testEquals() {
        // two identical ConfigValue instances – should be equal
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();

        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));
        assertTrue(cv1.equals(cv1)); // reflexive

        // different value – should not be equal
        ConfigValue cvDifferent = ConfigValue.builder()
                .withName("my.prop")
                .withValue("different")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();

        assertFalse(cv1.equals(cvDifferent));

        // null – should not be equal
        assertFalse(cv1.equals(null));

        // different type – should not be equal
        assertFalse(cv1.equals("some string"));
    }
}
