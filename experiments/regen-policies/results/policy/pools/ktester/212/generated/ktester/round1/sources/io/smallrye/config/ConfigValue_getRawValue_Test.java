package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getRawValue_Test {

    /**
     * Supplies a range of raw values covering normal, empty, whitespace,
     * control characters, Unicode and a very long string.
     *
     * @return a stream of arguments for the parameterised test
     */
    static Stream<Arguments> rawValueProvider() {
        String simple = "simpleValue";
        String empty = "";
        String leadingTrailing = "   leading and trailing spaces   ";
        String control = "\t\n\r";
        String unicode = "特殊字符🚀";
        // Very long string (10 000 'a' characters)
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        return Stream.of(arguments(simple), arguments(empty), // null raw value
        arguments((String) null), arguments(leadingTrailing), arguments(control), arguments(unicode), arguments(longString));
    }

    @Test
    void getRawValue_returnsValueWhenOnlyValueIsProvided() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withValue("myValue").build();
        // then
        assertEquals("myValue", configValue.getRawValue(), "When only a value is supplied, rawValue should be the same as the value");
    }

    @Test
    void getRawValue_returnsNullWhenNeitherValueNorRawValueIsProvided() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        // then
        assertNull(configValue.getRawValue(), "When no value or rawValue is supplied, rawValue should be null");
    }

    @Test
    void getRawValue_returnsExplicitRawValueWhenItIsSet() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withValue("displayedValue").withRawValue("actualRawValue").build();
        // then
        assertEquals("actualRawValue", configValue.getRawValue(), "When a rawValue is explicitly set, getRawValue must return that raw value");
        // also verify that the public value is still the one supplied via withValue()
        assertEquals("displayedValue", configValue.getValue(), "The public value should remain the one supplied via withValue()");
    }

    /**
     * Parameterised test that checks {@code getRawValue()} returns exactly
     * the raw value that was set, for a variety of inputs including
     * empty strings, whitespace, control characters, Unicode and a very
     * long string.
     *
     * @param rawValue the raw value supplied to the builder (may be {@code null})
     */
    @ParameterizedTest(name = "rawValue = \"{0}\"")
    @MethodSource("rawValueProvider")
    void getRawValue_returnsExactSuppliedValue(String rawValue) {
        // Build a ConfigValue with the supplied raw value.
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withRawValue(rawValue).build();
        // Verify that getRawValue() returns the same reference/value.
        assertEquals(rawValue, configValue.getRawValue(), () -> "Expected rawValue to be returned unchanged");
    }
}