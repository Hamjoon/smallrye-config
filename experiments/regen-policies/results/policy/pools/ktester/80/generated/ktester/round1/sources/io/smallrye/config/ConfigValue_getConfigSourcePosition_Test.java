package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getConfigSourcePosition_Test {

    /**
     * Supplies a mixture of default (not set) and explicit values,
     * including edge cases such as {@code Integer.MIN_VALUE} and {@code Integer.MAX_VALUE}.
     */
    private static Stream<Arguments> provideVariousPositions() {
        return Stream.of(// default – position not set
        Arguments.of(null, false, 0, "Default ConfigValue created via builder() without explicitly setting configSourcePosition should return 0."), // explicit positive
        Arguments.of(5, true, 5, "ConfigValue built with withConfigSourcePosition(5) should return 5."), // explicit negative values
        Arguments.of(-1, true, -1, "ConfigValue built with withConfigSourcePosition(-1) should correctly return -1."), Arguments.of(Integer.MAX_VALUE, true, Integer.MAX_VALUE, "ConfigValue built with withConfigSourcePosition(Integer.MAX_VALUE) should return Integer.MAX_VALUE."), // edge cases
        Arguments.of(Integer.MIN_VALUE, true, Integer.MIN_VALUE, "ConfigValue built with withConfigSourcePosition(Integer.MIN_VALUE) should return Integer.MIN_VALUE."), Arguments.of(0, true, 0, "ConfigValue built with withConfigSourcePosition(0) explicitly set should return 0."), Arguments.of(123456, true, 123456, "ConfigValue built with withConfigSourcePosition(123456) should return 123456."), Arguments.of(-100, true, -100, "ConfigValue built with withConfigSourcePosition(-100) should return -100."));
    }

    @Test
    void getConfigSourcePosition_returnsValueSetInBuilder() {
        // given
        int expectedPosition = 42;
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withConfigSourcePosition(expectedPosition).build();
        // when
        int actualPosition = configValue.getConfigSourcePosition();
        // then
        assertEquals(expectedPosition, actualPosition, "ConfigValue#getConfigSourcePosition() should return the value supplied via the builder");
    }

    @Test
    void getConfigSourcePosition_returnsZeroWhenNotSet() {
        // given – builder does not set a position, so the default should be 0
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").build();
        // when
        int actualPosition = configValue.getConfigSourcePosition();
        // then
        assertEquals(0, actualPosition, "When no position is supplied, ConfigValue#getConfigSourcePosition() should return the default 0");
    }

    @Test
    void getConfigSourcePosition_isIndependentOfOtherFields() {
        // given – set several other fields but keep position explicit
        int expectedPosition = 7;
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withLineNumber(3).withConfigSourcePosition(expectedPosition).build();
        // when
        int actualPosition = configValue.getConfigSourcePosition();
        // then
        assertEquals(expectedPosition, actualPosition, "Config source position must be returned correctly regardless of other builder fields");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideVariousPositions")
    void getConfigSourcePosition_variousValues(Integer positionToSet, boolean setPosition, int expected, String description) {
        // given
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("test.prop");
        if (setPosition) {
            builder.withConfigSourcePosition(positionToSet);
        }
        ConfigValue configValue = builder.build();
        // when
        int actual = configValue.getConfigSourcePosition();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getConfigSourcePosition_immutability_originalUnchanged() {
        // given – original instance with position 7
        ConfigValue original = ConfigValue.builder().withName("immutable.prop").withConfigSourcePosition(7).build();
        // when – create a new instance with a different position
        ConfigValue modified = original.withConfigSourcePosition(9);
        // then – both instances retain their respective values
        assertEquals(7, original.getConfigSourcePosition(), "Original ConfigValue should still report its initial position (7).");
        assertEquals(9, modified.getConfigSourcePosition(), "Modified ConfigValue should report the new position (9).");
        // also ensure they are distinct objects
        assertNotSame(original, modified, "withConfigSourcePosition should return a new ConfigValue instance.");
    }

    @Test
    void getConfigSourcePosition_immutability_defaultToExplicit() {
        // given – original instance created with default position (0)
        ConfigValue original = ConfigValue.builder().withName("immutable.default").build();
        // when – call withConfigSourcePosition(3)
        ConfigValue modified = original.withConfigSourcePosition(3);
        // then – original stays at 0, modified reports 3
        assertEquals(0, original.getConfigSourcePosition(), "Original ConfigValue (default) should still report position 0.");
        assertEquals(3, modified.getConfigSourcePosition(), "Modified ConfigValue should report the newly set position 3.");
        assertNotSame(original, modified, "Modification must produce a new ConfigValue instance.");
    }
}