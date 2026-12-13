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
                .withValue("123")
                // the builder in the current SmallRye Config version uses `withSource` instead of `withSourceName`
                .withSource("source")
                .withSourceOrdinal(100)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSource("source")
                .withSourceOrdinal(100)
                .build();

        // reflexive
        assertTrue(cv1.equals(cv1));

        // symmetric
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // null comparison
        assertFalse(cv1.equals(null));

        // different type
        assertFalse(cv1.equals("some string"));

        // different value field
        ConfigValue cvDiffValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("456")
                .withSource("source")
                .withSourceOrdinal(100)
                .build();
        assertFalse(cv1.equals(cvDiffValue));

        // different source name
        ConfigValue cvDiffSourceName = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSource("otherSource")
                .withSourceOrdinal(100)
                .build();
        assertFalse(cv1.equals(cvDiffSourceName));

        // different source ordinal
        ConfigValue cvDiffOrdinal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSource("source")
                .withSourceOrdinal(200)
                .build();
        assertFalse(cv1.equals(cvDiffOrdinal));
    }
}
