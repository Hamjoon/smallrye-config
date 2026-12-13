package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ConfigValue_getConfigSourcePosition_Test {

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("Verify that when a ConfigValue is created with configSourcePosition = 5, the getter returns 5.", 5, 5), Arguments.of("Verify that when a ConfigValue is created with configSourcePosition = 0, the getter returns 0.", 0, 0), Arguments.of("Verify that even if a negative configSourcePosition is set (edge case), the getter returns the stored value unchanged.", -1, -1));
    }

    private static Stream<Arguments> extremeValuesProvider() {
        return Stream.of(Arguments.of("Verify that the getter correctly returns Integer.MAX_VALUE when the ConfigValue is built with that position.", Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of("Verify that the getter correctly returns Integer.MIN_VALUE when the ConfigValue is built with that position.", Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void getConfigSourcePosition_defaultsToZeroWhenNotSet() {
        // Build a ConfigValue without explicitly setting the position
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withValue("value").build();
        // The builder does not set a position, therefore the default int value (0) is expected
        assertEquals(0, configValue.getConfigSourcePosition(), "When the position is not provided the getter should return the default value 0");
    }

    @Test
    void getConfigSourcePosition_returnsValueProvidedInBuilder() {
        // Choose an arbitrary, non‑zero position to make the test deterministic
        final int expectedPosition = 42;
        ConfigValue configValue = ConfigValue.builder().withName("another.prop").withValue("anotherValue").withConfigSourcePosition(expectedPosition).build();
        assertEquals(expectedPosition, configValue.getConfigSourcePosition(), "The getter must return the exact position that was supplied via the builder");
    }

    @Test
    void getConfigSourcePosition_isIndependentFromOtherFields() {
        // Verify that changing other builder fields does not affect the position value
        ConfigValue configValue = ConfigValue.builder().withName("prop.one").withValue("v1").withConfigSourcePosition(7).withConfigSourceName("sourceA").withConfigSourceOrdinal(100).withLineNumber(10).build();
        assertAll(() -> assertEquals(7, configValue.getConfigSourcePosition()), () -> assertEquals("sourceA", configValue.getConfigSourceName()), () -> assertEquals(100, configValue.getConfigSourceOrdinal()), () -> assertEquals(10, configValue.getLineNumber()));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void getConfigSourcePosition_basicFunctionality(String description, int suppliedPosition, int expected) {
        ConfigValue cv = ConfigValue.builder().withName("basic.prop").withValue("x").withConfigSourcePosition(suppliedPosition).build();
        assertEquals(expected, cv.getConfigSourcePosition(), () -> "Expected position " + expected + " for input " + suppliedPosition + ". " + description);
    }

    // -----------------------------------------------------------------
    @Test
    void getConfigSourcePosition_builderDefaultValue() {
        // No explicit configSourcePosition is supplied to the builder.
        ConfigValue cv = ConfigValue.builder().withName("default.prop").withValue("y").build();
        assertEquals(0, cv.getConfigSourcePosition(), "When a ConfigValue is created via the builder without explicitly setting a configSourcePosition, the getter should return the default value (0).");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeValuesProvider")
    void getConfigSourcePosition_extremeValues(String description, int suppliedPosition, int expected) {
        ConfigValue cv = ConfigValue.builder().withName("extreme.prop").withValue("z").withConfigSourcePosition(suppliedPosition).build();
        assertEquals(expected, cv.getConfigSourcePosition(), () -> "Extreme value test failed. " + description);
    }

    // -----------------------------------------------------------------
    @Test
    void getConfigSourcePosition_immutability_singleUpdate() {
        // Create original instance with position 10
        ConfigValue original = ConfigValue.builder().withName("immutable.prop").withValue("a").withConfigSourcePosition(10).build();
        // Apply withConfigSourcePosition(20) which must return a new instance
        ConfigValue updated = original.withConfigSourcePosition(20);
        assertAll(() -> assertEquals(10, original.getConfigSourcePosition(), "Original instance must retain its initial position (10)."), () -> assertEquals(20, updated.getConfigSourcePosition(), "Updated instance must reflect the new position (20)."));
    }

    @Test
    void getConfigSourcePosition_immutability_chainedUpdates() {
        // Start with position 3
        ConfigValue cv = ConfigValue.builder().withName("chain.prop").withValue("b").withConfigSourcePosition(3).build();
        // Chain two updates: first to 5, then to 7
        ConfigValue afterFirst = cv.withConfigSourcePosition(5);
        ConfigValue afterSecond = afterFirst.withConfigSourcePosition(7);
        assertAll(() -> assertEquals(3, cv.getConfigSourcePosition(), "Original instance should still report its initial position (3)."), () -> assertEquals(5, afterFirst.getConfigSourcePosition(), "After first update the instance should report position 5."), () -> assertEquals(7, afterSecond.getConfigSourcePosition(), "After second update the instance should report position 7."));
    }
}
