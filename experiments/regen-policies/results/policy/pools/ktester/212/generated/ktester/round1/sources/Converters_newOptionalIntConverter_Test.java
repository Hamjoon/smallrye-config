package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalIntConverter_Test {

    /* -------------------------------------------------------------
     *  Additional sanity checks (optional, but useful)
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Sanity checks for the created converter instance")
    class SanityChecks {

        @Test
        @DisplayName("Converter instance is not null")
        void converterIsNotNull() {
            Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
            Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
            assertNotNull(optionalIntConverter, "newOptionalIntConverter must return a non‑null converter");
        }

        @Test
        @DisplayName("Converter implements the MicroProfile Converter interface")
        void implementsConverterInterface() {
            Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
            Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
            assertTrue(optionalIntConverter instanceof Converter, "Returned object should implement org.eclipse.microprofile.config.spi.Converter");
        }
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// normal integer
        Arguments.of("42", OptionalInt.of(42)), // whitespace trimmed by the underlying trimming converter
        Arguments.of("   7   ", OptionalInt.of(7)), // empty string → empty OptionalInt
        Arguments.of("", OptionalInt.empty()), // negative number
        Arguments.of("-123", OptionalInt.of(-123)), // explicit plus sign
        Arguments.of("+99", OptionalInt.of(99)), // maximum int value
        Arguments.of("2147483647", OptionalInt.of(Integer.MAX_VALUE)), // whitespace + plus sign around zero
        Arguments.of("   +0   ", OptionalInt.of(0)));
    }

    private static Stream<String> invalidNumberProvider() {
        return Stream.of(// not a number
        "abc", // overflow > Integer.MAX_VALUE
        "2147483648", "not-a-number");
    }

    /**
     * Verify that a valid integer string is converted to an {@link OptionalInt}
     * containing the expected value.
     */
//     @Test
//     void convertValidInteger() {
//         Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
//         Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
//         OptionalInt result = optionalIntConverter.convert(input);
//         assertEquals(expected.isPresent(), result.isPresent(), "Presence of OptionalInt does not match expectation for input: " + input);
//         if (expected.isPresent()) {
//             assertEquals(expected.getAsInt(), result.getAsInt(), "Converted value does not match expected integer for input: " + input);
//         }
//     }

    /**
     * Verify that an empty string yields {@link OptionalInt#empty()}.
     */
    @Test
    void convertEmptyString() {
        Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
        OptionalInt result = optionalIntConverter.convert("");
        assertFalse(result.isPresent(), "OptionalInt should be empty for an empty string");
    }

    /**
     * Verify that a {@code null} input causes a {@link NullPointerException}
     * (the delegate converter is not expected to handle {@code null}).
     */
    @Test
    void convertNullThrowsNPE() {
        Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
        assertThrows(NullPointerException.class, () -> optionalIntConverter.convert(null), "Converting null should throw NullPointerException");
    }

    /**
     * Verify that a non‑numeric string results in a conversion exception.
     */
    @Test
    void convertInvalidNumberThrowsException() {
        Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
        assertThrows(RuntimeException.class, () -> optionalIntConverter.convert("not-a-number"), "Converting a non‑numeric string should throw a conversion exception");
    }

    /* -------------------------------------------------------------
     *  Delegate returns null – should be mapped to OptionalInt.empty()
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("When the delegate returns null the converter yields OptionalInt.empty()")
    void delegateReturnsNullResultsInEmptyOptional() {
        // Custom delegate that always returns null
        Converter<Integer> nullReturningDelegate = new Converter<Integer>() {

            @Override
            public Integer convert(String s) {
                return null;
            }
        };
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(nullReturningDelegate);
        OptionalInt result = optionalIntConverter.convert("any-value");
        assertFalse(result.isPresent(), "OptionalInt should be empty when delegate returns null");
    }

    /* -------------------------------------------------------------
     *  Delegate throws a runtime exception – should be propagated
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Runtime exceptions thrown by the delegate are propagated unchanged")
    void delegateThrowsRuntimeExceptionIsPropagated() {
        Converter<Integer> throwingDelegate = new Converter<Integer>() {

            @Override
            public Integer convert(String s) {
                throw new IllegalArgumentException("bad");
            }
        };
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(throwingDelegate);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> optionalIntConverter.convert("42"), "Exception from delegate should be propagated");
        assertEquals("bad", ex.getMessage(), "Exception message should be preserved");
    }

    /* -------------------------------------------------------------
     *  Null delegate at creation – should fail fast with NPE
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Creating an OptionalInt converter with a null delegate throws NullPointerException")
    void nullDelegateAtCreationThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newOptionalIntConverter(null), "Passing null delegate must result in NullPointerException");
    }
}