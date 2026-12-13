package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_26_STest {

    @Test
    public void testEquals() {
        // two identical ConfigValue instances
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

        // reflexive
        assertTrue(cv1.equals(cv1));

        // symmetric and logical equality
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // not equal to null
        assertFalse(cv1.equals(null));

        // not equal to an object of a different type
        assertFalse(cv1.equals("some string"));

        // differ by value
        ConfigValue cvDiffValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("different")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();
        assertFalse(cv1.equals(cvDiffValue));

        // differ by source ordinal
        ConfigValue cvDiffOrdinal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(200)
                .build();
        assertFalse(cv1.equals(cvDiffOrdinal));
    }
}
