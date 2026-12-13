package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_26_SBTest {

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
        // symmetric
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // different value -> not equal
        ConfigValue cvDiffValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("different")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();
        assertFalse(cv1.equals(cvDiffValue));

        // null comparison -> not equal
        assertFalse(cv1.equals(null));

        // different class -> not equal
        assertFalse(cv1.equals("some string"));

        // profile null vs non‑null -> not equal
        ConfigValue cvNullProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue cvNonNullProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        assertFalse(cvNullProfile.equals(cvNonNullProfile));

        // all optional fields null/zero -> equal
        ConfigValue cvAllNull1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)
                .withRawValue(null)
                .withProfile(null)
                .withConfigSourceName(null)
                .withConfigSourceOrdinal(0)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue cvAllNull2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)
                .withRawValue(null)
                .withProfile(null)
                .withConfigSourceName(null)
                .withConfigSourceOrdinal(0)
                .withConfigSourcePosition(0)
                .build();

        assertTrue(cvAllNull1.equals(cvAllNull2));
    }
}
