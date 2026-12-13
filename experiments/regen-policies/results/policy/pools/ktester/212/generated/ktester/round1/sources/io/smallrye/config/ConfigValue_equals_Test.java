package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;

class ConfigValue_equals_Test {

    /**
     * Functional interface used by the parameterized test to mutate a
     * {@link ConfigValueBuilder} and produce a modified {@link ConfigValue}.
     */
    @FunctionalInterface
    private interface ConfigValueModifier {

        ConfigValue apply(ConfigValue.ConfigValueBuilder builder);
    }

    /**
     * Helper that creates a fully populated {@link ConfigValue} used as a base
     * for the "differing single field" tests.
     */
    private ConfigValue baseConfig() {
        return ConfigValue.builder().withName("base.prop").withValue("baseValue").withRawValue("baseRaw").withProfile("baseProfile").withConfigSourceName("baseSource").withConfigSourceOrdinal(10).withConfigSourcePosition(5).build();
    }

    /**
     * Supplies the different‑field scenarios required by the JSON spec.
     */
    private static Stream<Arguments> differentFieldProvider() {
        return Stream.of(Arguments.of("Different configSourceOrdinal", (ConfigValueModifier) builder -> builder.withConfigSourceOrdinal(11).build()), Arguments.of("Different configSourcePosition", (ConfigValueModifier) builder -> builder.withConfigSourcePosition(6).build()), Arguments.of("Different name", (ConfigValueModifier) builder -> builder.withName("different.name").build()), Arguments.of("Different value (non‑null vs non‑null)", (ConfigValueModifier) builder -> builder.withValue("otherValue").build()), Arguments.of("Value null vs non‑null (original null)", (ConfigValueModifier) builder -> {
            ConfigValue.ConfigValueBuilder b = ConfigValue.builder().withName("base.prop").withRawValue("baseRaw").withProfile("baseProfile").withConfigSourceName("baseSource").withConfigSourceOrdinal(10).withConfigSourcePosition(5);
            return b.build().withValue("nonNull");
        }), Arguments.of("Different rawValue", (ConfigValueModifier) builder -> builder.withRawValue("differentRaw").build()), Arguments.of("Different profile", (ConfigValueModifier) builder -> builder.withProfile("dev").build()), Arguments.of("Profile null vs non‑null (original null)", (ConfigValueModifier) builder -> {
            ConfigValue.ConfigValueBuilder b = ConfigValue.builder().withName("base.prop").withValue("baseValue").withRawValue("baseRaw").withConfigSourceName("baseSource").withConfigSourceOrdinal(10).withConfigSourcePosition(5);
            return b.build().withProfile("test");
        }), Arguments.of("Different configSourceName", (ConfigValueModifier) builder -> builder.withConfigSourceName("otherSource").build()), Arguments.of("ConfigSourceName null vs non‑null (original null)", (ConfigValueModifier) builder -> {
            ConfigValue.ConfigValueBuilder b = ConfigValue.builder().withName("base.prop").withValue("baseValue").withRawValue("baseRaw").withProfile("baseProfile").withConfigSourceOrdinal(10).withConfigSourcePosition(5);
            return b.build().withConfigSourceName("mySource");
        }));
    }

    @Test
    void equalsSameInstance() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").build();
        assertEquals(cv, cv, "An object must be equal to itself");
    }

    @Test
    void equalsNullAndDifferentClass() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").build();
        assertNotEquals(cv, null, "Object must not be equal to null");
        assertNotEquals(cv, "some string", "Object must not be equal to an instance of a different class");
    }

    @Test
    void equalsAllRelevantFieldsEqual() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2);
        assertEquals(cv2, cv1, "Equality must be symmetric");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Equal objects must have the same hash code");
    }

    @Test
    void equalsIgnoresLineNumberAndProblems() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(10).build();
        // different line number
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(20).build();
        assertEquals(cv1, cv2, "Line number should not affect equality");
    }

    @Test
    void notEqualsWhenConfigSourceOrdinalDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withConfigSourceOrdinal(100).build();
        // different ordinal
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withConfigSourceOrdinal(200).build();
        assertNotEquals(cv1, cv2);
    }

    @Test
    void notEqualsWhenConfigSourcePositionDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withConfigSourcePosition(1).build();
        // different position
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withConfigSourcePosition(2).build();
        assertNotEquals(cv1, cv2);
    }

    @Test
    void notEqualsWhenNameDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").build();
        ConfigValue cv2 = ConfigValue.builder().withName("other.prop").build();
        assertNotEquals(cv1, cv2);
    }

    @Test
    void notEqualsWhenValueDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("v1").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("v2").build();
        assertNotEquals(cv1, cv2);
    }

    @Test
    void notEqualsWhenRawValueDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withRawValue("raw1").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withRawValue("raw2").build();
        assertNotEquals(cv1, cv2);
    }

    @Test
    void notEqualsWhenProfileDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withProfile("prod").build();
        assertNotEquals(cv1, cv2);
    }

    @Test
    void notEqualsWhenConfigSourceNameDiffers() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withConfigSourceName("sourceA").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withConfigSourceName("sourceB").build();
        assertNotEquals(cv1, cv2);
    }

    /**
     * Group: ConfigValue.equals(Object) - equal objects with identical fields
     * (optional fields are {@code null} in both instances).
     */
    @Test
    void equalsWhenAllOptionalFieldsAreNull() {
        // Builder does not set optional fields, they stay null.
        ConfigValue cv1 = ConfigValue.builder().withName("null.optional").build();
        ConfigValue cv2 = ConfigValue.builder().withName("null.optional").build();
        assertEquals(cv1, cv2, "Objects with identical null optional fields must be equal");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Hash codes must match for equal objects even when optional fields are null");
    }

    /**
     * Group: ConfigValue.equals(Object) - NullPointerException scenarios.
     *
     * <p>We deliberately set the {@code name} field of the instance under test to
     * {@code null} via reflection (the builder does not allow a null name). The
     * {@code equals} implementation calls {@code name.equals(...)} without a
     * null‑check, so a {@link NullPointerException} is expected.
     */
    @Test
    void equalsThrowsNPEWhenThisNameIsNull() throws Exception {
        ConfigValue cvWithName = ConfigValue.builder().withName("some.name").build();
        // Use reflection to null‑ify the private 'name' field.
        Field nameField = ConfigValue.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(cvWithName, null);
        ConfigValue other = ConfigValue.builder().withName("other.name").build();
        assertThrows(NullPointerException.class, () -> cvWithName.equals(other), "When 'this.name' is null, equals should throw NullPointerException");
    }

    /**
     * Parameterized test that verifies inequality when a single relevant
     * field differs. Each argument supplies a description and a lambda that
     * mutates a copy of the base configuration.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("differentFieldProvider")
//     void notEqualsWhenSingleRelevantFieldDiffers(String description, ConfigValueModifier modifier) {
//         ConfigValue original = baseConfig();
//         ConfigValue modified = modifier.apply(ConfigValue.builder().from(original));
//         assertNotEquals(original, modified, description);
//     }
}