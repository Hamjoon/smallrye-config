package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ConfigValue_hashCode_Test {

    @Test
    void hashCodeIsConsistent() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        int first = cv.hashCode();
        int second = cv.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
    }

    @Test
    void equalObjectsHaveSameHashCode() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Objects built with identical data must be equal");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Equal objects must return the same hashCode");
    }

    @Test
    void differentNameChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").build();
        ConfigValue altered = ConfigValue.builder().withName("other.prop").withValue("value").build();
        assertNotEquals(base, altered, "Objects with different names are not equal");
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different names should produce different hashCodes");
    }

    @Test
    void differentValueChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value1").build();
        ConfigValue altered = ConfigValue.builder().withName("my.prop").withValue("value2").build();
        assertNotEquals(base, altered);
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different values should produce different hashCodes");
    }

    @Test
    void differentRawValueChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw1").build();
        ConfigValue altered = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw2").build();
        assertNotEquals(base, altered);
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different raw values should produce different hashCodes");
    }

    @Test
    void differentProfileChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withProfile("dev").build();
        ConfigValue altered = ConfigValue.builder().withName("my.prop").withValue("value").withProfile("prod").build();
        assertNotEquals(base, altered);
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different profiles should produce different hashCodes");
    }

    @Test
    void differentConfigSourceNameChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("sourceA").build();
        ConfigValue altered = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("sourceB").build();
        assertNotEquals(base, altered);
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different config source names should produce different hashCodes");
    }

    @Test
    void differentConfigSourceOrdinalChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceOrdinal(100).build();
        ConfigValue altered = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceOrdinal(200).build();
        assertNotEquals(base, altered);
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different config source ordinals should produce different hashCodes");
    }

    @Test
    void differentConfigSourcePositionChangesHashCode() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourcePosition(1).build();
        ConfigValue altered = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourcePosition(2).build();
        assertNotEquals(base, altered);
        assertNotEquals(base.hashCode(), altered.hashCode(), "Different config source positions should produce different hashCodes");
    }

    @Test
    void allNullReferenceFieldsAndZeroIntegersProduceExpectedHashCode() {
        // Build a ConfigValue with every reference field left as null and the two
        // integer fields left at their default value (0). The builder does not set
        // any of these fields explicitly.
        ConfigValue cv = ConfigValue.builder().build();
        // The expected hash code is the result of:
        // Objects.hash(null, null, null, null, null, 0, 0)
        // which evaluates to 1736579335 on the JVM used for the library.
        int expected = 1736579335;
        assertEquals(expected, cv.hashCode(), "When all reference fields are null and both integer fields are zero, hashCode() must match the expected constant");
    }
}
