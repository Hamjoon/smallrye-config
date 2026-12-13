package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getConfigSourcePosition_Test {

    private ConfigValue defaultConfigValue;

    private ConfigValue customConfigValue;

    @BeforeEach
    void setupBeforeEach() {
        // Builder without an explicit position – defaults to 0
        defaultConfigValue = ConfigValue.builder().withName("my.prop").build();
        // Builder with an explicit position
        customConfigValue = ConfigValue.builder().withName("my.prop").withConfigSourcePosition(42).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        defaultConfigValue = null;
        customConfigValue = null;
    }

    /**
     * Supplies a range of positions, including the default (0), a positive value, and a negative value.
     */
    private static Stream<Integer> positionProvider() {
        return Stream.of(0, 42, -7);
    }

    @Test
    void defaultConfigSourcePosition_isZero() {
        assertEquals(0, defaultConfigValue.getConfigSourcePosition(), "When the position is not set the default should be 0");
    }

    @Test
    void customConfigSourcePosition_isReturnedCorrectly() {
        assertEquals(42, customConfigValue.getConfigSourcePosition(), "The position set via the builder must be returned by the getter");
    }

    @Test
    void withConfigSourcePosition_createsNewInstanceWithUpdatedPosition() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").build();
        ConfigValue updated = original.withConfigSourcePosition(10);
        // The new instance reflects the new position
        assertEquals(10, updated.getConfigSourcePosition(), "The new ConfigValue should expose the updated position");
        // The original instance remains unchanged (immutability)
        assertEquals(0, original.getConfigSourcePosition(), "The original ConfigValue must keep its original position");
    }

    /**
     * Parameterized test that verifies the getter returns the exact value supplied to the builder,
     * covering positive, zero and negative scenarios.
     */
    @ParameterizedTest(name = "builder with position {0} should return {0}")
    @MethodSource("positionProvider")
    void builderWithVariousPositions_returnsExactValue(int position) {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withConfigSourcePosition(position).build();
        assertEquals(position, cv.getConfigSourcePosition(), () -> "Expected config source position to be " + position);
    }
}