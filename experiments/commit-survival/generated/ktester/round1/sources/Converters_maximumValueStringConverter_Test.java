package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.function.Function;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_Test {

    /**
     * A converter that always returns {@code null}. Used to verify NPE handling.
     */
    @SuppressWarnings("unchecked")
    private static final Converter<Object> NULL_RETURNING_CONVERTER = s -> null;

    @Test
    void inclusiveMaximumAllowsValueEqualToMaximum() {
        // given: an integer converter limited to a maximum value of 10 (inclusive)
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", true);
        // when: converting a value lower than the maximum
        Integer lower = limited.convert("5");
        // then: conversion succeeds
        assertEquals(5, lower);
        // when: converting a value equal to the maximum
        Integer equal = limited.convert("10");
        // then: conversion succeeds because the limit is inclusive
        assertEquals(10, equal);
    }

    @Test
    void exclusiveMaximumRejectsValueEqualToMaximum() {
        // given: an integer converter limited to a maximum value of 10 (exclusive)
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", false);
        // when: converting a value lower than the maximum
        Integer lower = limited.convert("9");
        // then: conversion succeeds
        assertEquals(9, lower);
        // when: converting a value equal to the maximum
        // then: conversion must fail (IllegalArgumentException is the type used by the
        // implementation for range violations)
        assertThrows(IllegalArgumentException.class, () -> limited.convert("10"));
    }

    @Test
    void valueAboveMaximumAlwaysFails() {
        // given: an integer converter with an inclusive maximum of 20
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "20", true);
        // when: converting a value above the maximum
        // then: an exception is thrown
        assertThrows(IllegalArgumentException.class, () -> limited.convert("21"));
    }

    @Test
    void invalidMaximumStringIsReportedByDelegate() {
        // The delegate (INTEGER_CONVERTER) will try to parse the maximum value.
        // Supplying a non‑numeric string must therefore cause the delegate to throw
        // an IllegalArgumentException (wrapped by ConfigMessages.msg.integerExpected).
        assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "not-a-number", true));
    }

    @Test
    void nullInputIsHandledByDelegate() {
        // The delegate converter (INTEGER_CONVERTER) throws NullPointerException for null.
        // The wrapper returned by maximumValueStringConverter must propagate that.
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "100", true);
        assertThrows(NullPointerException.class, () -> limited.convert(null));
    }

    @Test
    void delegateConversionFailureForInputValue() {
        // The underlying INTEGER_CONVERTER cannot parse "abc"
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", true);
        assertThrows(IllegalArgumentException.class, () -> limited.convert("abc"));
    }

    @Test
    void nullDelegateCausesFactoryFailure() {
        // Passing a null delegate must fail early (NPE)
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, "10", true));
    }

    @Test
    void nullMaximumStringCausesFactoryFailure() {
        // The delegate cannot convert a null maximum string – expect NPE
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
    }

    @Test
    void delegateReturnsNullForMaximumLeadsToNPEDuringConversion() {
        // The delegate returns null for the maximum value; later comparison triggers NPE
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = (Converter<Integer>) (Converter<?>) NULL_RETURNING_CONVERTER;
        Converter<Integer> limited = Converters.maximumValueStringConverter(converter, "any", true);
        assertThrows(NullPointerException.class, () -> limited.convert("123"));
    }

    @Test
    void delegateReturnsNullForInputLeadsToNPEDuringComparison() {
        // The delegate returns null for the actual input value; the wrapper tries to compare null
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = (Converter<Integer>) (Converter<?>) NULL_RETURNING_CONVERTER;
        Converter<Integer> limited = Converters.maximumValueStringConverter(converter, "valid", true);
        assertThrows(NullPointerException.class, () -> limited.convert("test"));
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest
    @CsvSource({ // inclusive – equal value should be accepted
    // inclusive – lower value should be accepted
    "5.5,true,5.5", "5.5,true,4.9" })
    void doubleInclusiveMaximumAcceptsEqualOrLower(String max, boolean inclusive, String input) {
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, max, inclusive);
        Double result = limited.convert(input);
        assertEquals(Double.valueOf(input), result);
    }

    @Test
    void doubleExclusiveMaximumRejectsEqualValue() {
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "5.5", false);
        assertThrows(IllegalArgumentException.class, () -> limited.convert("5.5"));
    }

    @Test
    void doubleExclusiveMaximumAcceptsLowerValue() {
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "5.5", false);
        Double result = limited.convert("5.4");
        assertEquals(5.4, result);
    }

    @Test
    void doubleNaNAsMaximumLeadsToFailureForAnyConversion() {
        // "NaN" parses to Double.NaN – any comparison with NaN should be considered invalid
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "NaN", true);
        // Even a perfectly valid numeric string must be rejected
        assertThrows(IllegalArgumentException.class, () -> limited.convert("1.0"));
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest
    @CsvSource({ // inclusive – equal string accepted
    // inclusive – lower string accepted
    "m,true,m", "m,true,a" })
    void stringInclusiveMaximumAcceptsEqualOrLower(String max, boolean inclusive, String input) {
        Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, max, inclusive);
        String result = limited.convert(input);
        assertEquals(input, result);
    }

    @Test
    void stringExclusiveMaximumRejectsEqualValue() {
        Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, "m", false);
        assertThrows(IllegalArgumentException.class, () -> limited.convert("m"));
    }

    @Test
    void stringExclusiveMaximumAcceptsLowerValue() {
        Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, "m", false);
        String result = limited.convert("a");
        assertEquals("a", result);
    }

    // -----------------------------------------------------------------------
    @Test
    void booleanConverterWithNonBooleanMaximumFailsAtFactoryTime() {
        // The BOOLEAN_CONVERTER cannot parse "maybe"
        assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "maybe", true));
    }

    // -----------------------------------------------------------------------
    @Test
    void customNullReturningDelegateMaximumLeadsToNPEOnFirstUse() {
        @SuppressWarnings("unchecked")
        Converter<String> nullReturning = (Converter<String>) (Converter<?>) NULL_RETURNING_CONVERTER;
        // Factory should succeed (the delegate returns null for the maximum)
        Converter<String> limited = Converters.maximumValueStringConverter(nullReturning, "any", true);
        // The first conversion attempt must fail because the maximum bound is null
        assertThrows(NullPointerException.class, () -> limited.convert("test"));
    }
}
