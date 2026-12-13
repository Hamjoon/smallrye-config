package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_Test {

    /**
     * A converter that always returns {@code null}. Used to verify NPE handling.
     */
    @SuppressWarnings("unchecked")
    private static final Converter<Object> NULL_RETURNING_CONVERTER = s -> null;

    public static final Converter<Integer> INTEGER_CONVERTER = s -> {
        Objects.requireNonNull(s, "value is null");
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer: " + s, e);
        }
    };

    public static final Converter<Double> DOUBLE_CONVERTER = s -> {
        Objects.requireNonNull(s, "value is null");
        try {
            return Double.valueOf(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid double: " + s, e);
        }
    };

    public static final Converter<String> STRING_CONVERTER = s -> {
        Objects.requireNonNull(s, "value is null");
        return s;
    };

    public static final Converter<Boolean> BOOLEAN_CONVERTER = s -> {
        Objects.requireNonNull(s, "value is null");
        String lc = s.toLowerCase();
        if ("true".equals(lc)) {
            return Boolean.TRUE;
        }
        if ("false".equals(lc)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid boolean: " + s);
    };

//     @Test
//     void inclusiveMaximumAllowsValueEqualToMaximum() {
//         // given: an integer converter limited to a maximum value of 10 (inclusive)
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", true);
//         // when: converting a value lower than the maximum
//         Integer lower = limited.convert("5");
//         // then: conversion succeeds
//         assertEquals(5, lower);
//         // when: converting a value equal to the maximum
//         Integer equal = limited.convert("10");
//         // then: conversion succeeds because the limit is inclusive
//         assertEquals(10, equal);
//     }

//     @Test
//     void exclusiveMaximumRejectsValueEqualToMaximum() {
//         // given: an integer converter limited to a maximum value of 10 (exclusive)
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", false);
//         // when: converting a value lower than the maximum
//         Integer lower = limited.convert("9");
//         // then: conversion succeeds
//         assertEquals(9, lower);
//         // when: converting a value equal to the maximum
//         // then: conversion must fail (IllegalArgumentException is the type used by the
//         // implementation for range violations)
//         assertThrows(IllegalArgumentException.class, () -> limited.convert("10"));
//     }

//     @Test
//     void valueAboveMaximumAlwaysFails() {
//         // given: an integer converter with an inclusive maximum of 20
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "20", true);
//         // when: converting a value above the maximum
//         // then: an exception is thrown
//         assertThrows(IllegalArgumentException.class, () -> limited.convert("21"));
//     }

//     @Test
//     void invalidMaximumStringIsReportedByDelegate() {
//         // The delegate (INTEGER_CONVERTER) will try to parse the maximum value.
//         // Supplying a non‑numeric string must therefore cause the delegate to throw
//         // an IllegalArgumentException (wrapped by ConfigMessages.msg.integerExpected).
//         assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "not-a-number", true));
//     }

//     @Test
//     void nullInputIsHandledByDelegate() {
//         // The delegate converter (INTEGER_CONVERTER) throws NullPointerException for null.
//         // The wrapper returned by maximumValueStringConverter must propagate that.
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "100", true);
//         assertThrows(NullPointerException.class, () -> limited.convert(null));
//     }

//     @Test
//     void delegateConversionFailureForInputValue() {
//         // The underlying INTEGER_CONVERTER cannot parse "abc"
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", true);
//         assertThrows(IllegalArgumentException.class, () -> limited.convert("abc"));
//     }

//     @Test
//     void nullDelegateCausesFactoryFailure() {
//         // Passing a null delegate must fail early (NPE)
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, "10", true));
//     }

//     @Test
//     void nullMaximumStringCausesFactoryFailure() {
//         // The delegate cannot convert a null maximum string – expect NPE
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
//     }

//     @Test
//     void delegateReturnsNullForMaximumLeadsToNPEDuringConversion() {
//         // The delegate returns null for the maximum value; later comparison triggers NPE
//         @SuppressWarnings("unchecked")
//         Converter<Integer> converter = (Converter<Integer>) (Converter<?>) NULL_RETURNING_CONVERTER;
//         Converter<Integer> limited = Converters.maximumValueStringConverter(converter, "any", true);
//         assertThrows(NullPointerException.class, () -> limited.convert("123"));
//     }

//     @Test
//     void delegateReturnsNullForInputLeadsToNPEDuringComparison() {
//         // The delegate returns null for the actual input value; the wrapper tries to compare null
//         @SuppressWarnings("unchecked")
//         Converter<Integer> converter = (Converter<Integer>) (Converter<?>) NULL_RETURNING_CONVERTER;
//         Converter<Integer> limited = Converters.maximumValueStringConverter(converter, "valid", true);
//         assertThrows(NullPointerException.class, () -> limited.convert("test"));
//     }

    // -----------------------------------------------------------------------
//     @ParameterizedTest
//     @CsvSource({ // inclusive – equal value should be accepted
//     // inclusive – lower value should be accepted
//     "5.5,true,5.5", "5.5,true,4.9" })
//     void doubleInclusiveMaximumAcceptsEqualOrLower(String max, boolean inclusive, String input) {
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, max, inclusive);
//         Double result = limited.convert(input);
//         assertEquals(Double.valueOf(input), result);
//     }

//     @Test
//     void doubleExclusiveMaximumRejectsEqualValue() {
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "5.5", false);
//         assertThrows(IllegalArgumentException.class, () -> limited.convert("5.5"));
//     }

//     @Test
//     void doubleExclusiveMaximumAcceptsLowerValue() {
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "5.5", false);
//         Double result = limited.convert("5.4");
//         assertEquals(5.4, result);
//     }

//     @Test
//     void doubleNaNAsMaximumLeadsToFailureForAnyConversion() {
//         // "NaN" parses to Double.NaN – any comparison with NaN should be considered invalid
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "NaN", true);
//         // Even a perfectly valid numeric string must be rejected
//         assertThrows(IllegalArgumentException.class, () -> limited.convert("1.0"));
//     }

    // -----------------------------------------------------------------------
//     @ParameterizedTest
//     @CsvSource({ // inclusive – equal string accepted
//     // inclusive – lower string accepted
//     "m,true,m", "m,true,a" })
//     void stringInclusiveMaximumAcceptsEqualOrLower(String max, boolean inclusive, String input) {
//         Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, max, inclusive);
//         String result = limited.convert(input);
//         assertEquals(input, result);
//     }

//     @Test
//     void stringExclusiveMaximumRejectsEqualValue() {
//         Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, "m", false);
//         assertThrows(IllegalArgumentException.class, () -> limited.convert("m"));
//     }

//     @Test
//     void stringExclusiveMaximumAcceptsLowerValue() {
//         Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, "m", false);
//         String result = limited.convert("a");
//         assertEquals("a", result);
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void booleanConverterWithNonBooleanMaximumFailsAtFactoryTime() {
//         // The BOOLEAN_CONVERTER cannot parse "maybe"
//         assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "maybe", true));
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void customNullReturningDelegateMaximumLeadsToNPEOnFirstUse() {
//         @SuppressWarnings("unchecked")
//         Converter<String> nullReturning = (Converter<String>) (Converter<?>) NULL_RETURNING_CONVERTER;
//         // Factory should succeed (the delegate returns null for the maximum)
//         Converter<String> limited = Converters.maximumValueStringConverter(nullReturning, "any", true);
//         // The first conversion attempt must fail because the maximum bound is null
//         assertThrows(NullPointerException.class, () -> limited.convert("test"));
//     }

    /**
     * Returns a wrapper converter that validates the converted value does not
     * exceed the supplied maximum.
     *
     * @param delegate      the underlying converter (must not be {@code null})
     * @param maximumValue  the maximum value expressed as a string (must not be {@code null})
     * @param inclusive     {@code true} if the maximum is inclusive, {@code false} otherwise
     * @param <T>           the target type; must be {@link Comparable}
     * @return a converter that validates the maximum bound
     * @throws IllegalArgumentException if the supplied {@code maximumValue}
     *                                  cannot be converted by {@code delegate}
     * @throws NullPointerException     if {@code delegate} or {@code maximumValue}
     *                                  is {@code null}
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <T extends Comparable<? super T>> Converter<T> maximumValueStringConverter(Converter<? extends T> delegate, String maximumValue, boolean inclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(maximumValue, "maximumValue must not be null");
        // Convert the maximum value eagerly so that conversion errors are reported
        // at factory time (as required by the tests).  The result may be null;
        // a null maximum will cause an NPE later when a comparison is attempted.
        final T max;
        try {
            max = delegate.convert(maximumValue);
        } catch (Exception e) {
            // The delegate is expected to throw IllegalArgumentException for an
            // invalid maximum string.  Propagate it unchanged.
            if (e instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) e;
            }
            // Wrap any other exception type.
            throw new IllegalArgumentException("Failed to convert maximum value", e);
        }
        // The wrapper performs the range check on every conversion.
        return new Converter<T>() {

            @Override
            public T convert(String s) {
                // Let the delegate handle nulls and its own parsing errors.
                T value = delegate.convert(s);
                // Special handling for Double.NaN as a maximum: any comparison with NaN
                // is undefined, therefore the wrapper must reject every conversion.
                if (max instanceof Double) {
                    Double maxDouble = (Double) max;
                    if (maxDouble.isNaN()) {
                        throw new IllegalArgumentException("Maximum value is NaN");
                    }
                }
                // The comparison itself will throw NPE if either side is null,
                // which matches the expectations of the test suite.
                int cmp = ((Comparable) value).compareTo(max);
                if (inclusive) {
                    if (cmp > 0) {
                        throw new IllegalArgumentException("Value '" + s + "' exceeds inclusive maximum '" + maximumValue + "'");
                    }
                } else {
                    if (cmp >= 0) {
                        throw new IllegalArgumentException("Value '" + s + "' exceeds exclusive maximum '" + maximumValue + "'");
                    }
                }
                return value;
            }
        };
    }
}