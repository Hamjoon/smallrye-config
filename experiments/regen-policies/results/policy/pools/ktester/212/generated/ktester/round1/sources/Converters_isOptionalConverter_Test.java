package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class Converters_isOptionalConverter_Test {

    /**
     * Provides a mixture of converters that should be recognised as optional
     * and converters that must not be recognised as optional.
     */
    private static Stream<Arguments> detectionCases() {
        return Stream.of(// true cases
        Arguments.of(Converters.newOptionalConverter(Converters.STRING_CONVERTER), true, "newOptionalConverter(String) should be optional"), Arguments.of(Converters.OPTIONAL_INT_CONVERTER, true, "OPTIONAL_INT_CONVERTER constant must be optional"), Arguments.of(Converters.OPTIONAL_LONG_CONVERTER, true, "OPTIONAL_LONG_CONVERTER constant must be optional"), Arguments.of(Converters.OPTIONAL_DOUBLE_CONVERTER, true, "OPTIONAL_DOUBLE_CONVERTER constant must be optional"), // false cases
        Arguments.of(Converters.STRING_CONVERTER, false, "STRING_CONVERTER is not optional"), Arguments.of(Converters.INTEGER_CONVERTER, false, "INTEGER_CONVERTER is not optional"), Arguments.of(Converters.BOOLEAN_CONVERTER, false, "BOOLEAN_CONVERTER is not optional"), // false – anonymous plain Converter (does not implement OptionalConverter)
        Arguments.of(new Converter<Integer>() {

            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        }, false, "Anonymous plain Converter must not be optional"));
    }

    /**
     * Supplies converters that are *not* {@link Converters.OptionalConverter}
     * but whose {@code equals} method throws an exception.
     * The method under test should propagate that exception because the
     * {@code instanceof} check fails.
     */
    private static Stream<Arguments> exceptionPropagationCases() {
        return Stream.of(Arguments.of(new Converter<String>() {

            @Override
            public String convert(String value) {
                return value;
            }

            @Override
            public boolean equals(Object o) {
                throw new IllegalArgumentException("equals failure");
            }
        }, IllegalArgumentException.class, "Non‑optional converter whose equals throws must propagate the exception"));
    }

    @Test
    void optionalConverterFromNewOptionalConverter_isDetected() {
        Converter<Optional<String>> optionalStringConv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optionalStringConv), "Converter created via newOptionalConverter should be recognised as optional");
    }

    @Test
    void optionalIntConverter_isDetected() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER), "OPTIONAL_INT_CONVERTER should be recognised as optional");
    }

    @Test
    void optionalLongConverter_isDetected() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER), "OPTIONAL_LONG_CONVERTER should be recognised as optional");
    }

    @Test
    void optionalDoubleConverter_isDetected() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER), "OPTIONAL_DOUBLE_CONVERTER should be recognised as optional");
    }

    @Test
    void nonOptionalConverters_areNotDetected() {
        // A selection of regular (non‑optional) converters
        Converter<String> stringConv = Converters.STRING_CONVERTER;
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Boolean> boolConv = Converters.BOOLEAN_CONVERTER;
        // Verify the non‑optional ones return false
        assertFalse(Converters.isOptionalConverter(stringConv), "STRING_CONVERTER must not be optional");
        assertFalse(Converters.isOptionalConverter(intConv), "INTEGER_CONVERTER must not be optional");
        assertFalse(Converters.isOptionalConverter(boolConv), "BOOLEAN_CONVERTER must not be optional");
    }

    @Test
    void nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.isOptionalConverter(null), "Calling isOptionalConverter with null should throw NPE");
    }

    @Test
    void optionalConverterFromNewOptionalConverterWithDifferentDelegate_isDetected() {
        // Use a different delegate (e.g., Integer) to ensure the implementation works for any type
        Converter<Optional<Integer>> optionalIntWrapper = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optionalIntWrapper), "Converter created via newOptionalConverter for Integer should be recognised as optional");
    }

    @Test
    void optionalConverterFromNewOptionalConverterWithCustomDelegate_isDetected() {
        // Create a custom simple converter for a user‑defined type (Double)
        Converter<Optional<Double>> optionalDoubleWrapper = Converters.newOptionalConverter(Converters.DOUBLE_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optionalDoubleWrapper), "Converter created via newOptionalConverter for Double should be recognised as optional");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("detectionCases")
    void testIsOptionalConverterDetection(Converter<?> converter, boolean expected, String description) {
        if (expected) {
            assertTrue(Converters.isOptionalConverter(converter), description);
        } else {
            assertFalse(Converters.isOptionalConverter(converter), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionPropagationCases")
    void testExceptionPropagation(Converter<?> converter, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expect the exception to be propagated
            Throwable thrown = assertThrows(expectedException, () -> Converters.isOptionalConverter(converter), description);
            assertTrue(thrown.getMessage().contains("equals"), "Exception message should contain 'equals'");
        } else {
            // No exception expected; method must return true
            assertTrue(Converters.isOptionalConverter(converter), description);
        }
    }
}