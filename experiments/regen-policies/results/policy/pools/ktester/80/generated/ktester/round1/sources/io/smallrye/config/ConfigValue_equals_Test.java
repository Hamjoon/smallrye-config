package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_equals_Test {

    private static Stream<Arguments> fieldVariationProvider() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        return Stream.of(// Different configSourceOrdinal
        Arguments.of("configSourceOrdinal", base, ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(// <-- different
        101).withConfigSourcePosition(1).build()), // Different configSourcePosition
        Arguments.of("configSourcePosition", base, ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(// <-- different
        2).build()), // Different name
        Arguments.of("name", base, ConfigValue.builder().withName(// <-- different
        "other.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build()), // Different value (and rawValue)
        Arguments.of("value/rawValue", base, ConfigValue.builder().withName("my.prop").withValue(// <-- different
        "456").withRawValue(// <-- different
        "456").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build()), // Different rawValue only
        Arguments.of("rawValue", base, ConfigValue.builder().withName("my.prop").withValue("123").withRawValue(// <-- different
        "XYZ").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build()), // Different profile
        Arguments.of("profile", base, ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile(// <-- different
        "prod").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build()), // Different configSourceName
        Arguments.of("configSourceName", base, ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName(// <-- different
        "otherSrc").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build()), // Other object has null for value, rawValue and profile while base has non‑null
        Arguments.of("null value/rawValue/profile in other", base, ConfigValue.builder().withName("my.prop").withValue(// <-- null
        null).withRawValue(// <-- null
        null).withProfile(// <-- null
        null).withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build()));
    }

    /**
     * Two ConfigValue instances built with identical data must be equal.
     */
    @Test
    void equalsWhenAllRelevantFieldsMatch() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(// lineNumber is *not* part of equals()
        10).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(// different lineNumber – should still be equal
        20).build();
        assertEquals(cv1, cv2, "ConfigValues with identical relevant fields must be equal");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Equal objects must have the same hashCode");
    }

    /**
     * Changing any field that participates in equals() must break equality.
     */
    @Test
    void notEqualsWhenRelevantFieldDiffers() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        // Different name
        ConfigValue diffName = ConfigValue.builder().withName("other.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertNotEquals(base, diffName, "Different name must make objects unequal");
        // Different value
        ConfigValue diffValue = ConfigValue.builder().withName("my.prop").withValue("other").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertNotEquals(base, diffValue, "Different value must make objects unequal");
        // Different rawValue
        ConfigValue diffRaw = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("otherRaw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertNotEquals(base, diffRaw, "Different rawValue must make objects unequal");
        // Different profile
        ConfigValue diffProfile = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("prod").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertNotEquals(base, diffProfile, "Different profile must make objects unequal");
        // Different config source name
        ConfigValue diffSourceName = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("otherSource").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertNotEquals(base, diffSourceName, "Different config source name must make objects unequal");
        // Different config source ordinal
        ConfigValue diffOrdinal = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(200).withConfigSourcePosition(1).build();
        assertNotEquals(base, diffOrdinal, "Different config source ordinal must make objects unequal");
        // Different config source position
        ConfigValue diffPosition = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(2).build();
        assertNotEquals(base, diffPosition, "Different config source position must make objects unequal");
    }

    /**
     * Equality must be reflexive, symmetric and handle null / different class correctly.
     */
    @Test
    void equalsContractEdgeCases() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").build();
        // Reflexive
        assertEquals(cv, cv, "Object must be equal to itself");
        // Null
        assertNotEquals(cv, null, "Object must not be equal to null");
        // Different class
        assertNotEquals(cv, "some string", "Object must not be equal to an instance of another class");
    }

    /**
     * The lineNumber field is deliberately ignored by equals().
     * This test confirms that two instances differing only in lineNumber are still equal.
     */
    @Test
    void equalsIgnoresLineNumber() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(999).build();
        assertEquals(cv1, cv2, "Line number differences must not affect equality");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEqualsSelf() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertTrue(cv.equals(cv), "The same instance must be equal to itself (reference equality).");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEqualsNull() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").build();
        assertFalse(cv.equals(null), "equals(null) must return false.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEqualsDifferentClass() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").build();
        assertFalse(cv.equals("a plain String"), "equals() must return false when the argument is of a different class.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEqualsAllFieldsEqual() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Objects with identical relevant fields must be equal.");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Equal objects must have the same hashCode.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fieldVariationProvider")
    void testEqualsFieldVariations(String description, ConfigValue base, ConfigValue other) {
        assertNotEquals(base, other, "Objects differing in " + description + " must not be equal.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEqualsNameNullNPE() {
        ConfigValue withNullName = ConfigValue.builder().withName(// name is null
        null).withValue("v").withRawValue("v").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue other = ConfigValue.builder().withName("any").withValue("v").withRawValue("v").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        // The implementation does `name.equals(that.name)`, so a null name triggers NPE.
        assertThrows(NullPointerException.class, () -> withNullName.equals(other), "When the invoking ConfigValue has a null 'name', equals() must throw NullPointerException.");
    }
}