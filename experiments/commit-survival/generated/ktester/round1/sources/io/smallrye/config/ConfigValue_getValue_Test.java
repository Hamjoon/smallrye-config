package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getValue_Test {

    /**
     * Supplies the different input / expected pairs for the parameterized test.
     *
     * @return a stream of arguments: (suppliedValue, expectedValue)
     */
    private static Stream<Arguments> provideValues() {
        return Stream.of(// Regular non‑empty string
        Arguments.of("Hello, World!", "Hello, World!"), // Empty string
        Arguments.of("", ""), // No value set → null
        Arguments.of(null, null));
    }

    @Test
    void getValueReturnsConfiguredValue() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withValue("expectedValue").build();
        // when
        String actual = configValue.getValue();
        // then
        assertEquals("expectedValue", actual, "ConfigValue#getValue() should return the value set via the builder");
    }

    @Test
    void getValueReturnsNullWhenNoValueSet() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").// value is not set, defaults to null
        build();
        // when
        String actual = configValue.getValue();
        // then
        assertNull(actual, "ConfigValue#getValue() should return null when no value has been provided");
    }

    /**
     * Parameterized test that verifies {@link ConfigValue#getValue()} returns the exact value
     * supplied via the builder, an empty string, or {@code null} when no value is set.
     *
     * @param suppliedValue the value passed to the builder (may be {@code null})
     * @param expectedValue the expected result from {@code getValue()}
     */
    @ParameterizedTest(name = "{index}: supplied=''{0}'' → expected=''{1}''")
    @MethodSource("provideValues")
    void getValueReturnsExpected(String suppliedValue, String expectedValue) {
        // Build a ConfigValue with a fixed name; conditionally set the value.
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("test.prop");
        if (suppliedValue != null) {
            builder = builder.withValue(suppliedValue);
        }
        ConfigValue configValue = builder.build();
        // Exercise the method under test.
        String actual = configValue.getValue();
        // Verify the result matches the expectation.
        assertEquals(expectedValue, actual, () -> "ConfigValue#getValue() should return the value supplied via the builder");
    }
}
