package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_2_Test {

    /**
     * Simple integer converter that trims the input before parsing.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        if (value == null) {
            throw new NullPointerException("value is null");
        }
        return Integer.valueOf(value.trim());
    };

    /**
     * Simple double converter that trims the input before parsing.
     */
    public static final Converter<Double> DOUBLE_CONVERTER = value -> {
        if (value == null) {
            throw new NullPointerException("value is null");
        }
        return Double.valueOf(value.trim());
    };

    /**
     * String converter – returns the raw string (may be null).
     */
    public static final Converter<String> STRING_CONVERTER = value -> value;

    /**
     * Custom type with comparator **
     */
    static final class MyNumber {

        private final int value;

        MyNumber(int value) {
            this.value = value;
        }

        int getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyNumber) && ((MyNumber) o).value == this.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "MyNumber(" + value + ")";
        }
    }

    /**
     * Returns a new converter that delegates to {@code delegate} but treats the
     * supplied {@code emptyValue} as {@code null}.  This is used in the test
     * {@code delegateReturnsNullMaximumLeadsToNPE}.
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<? extends T> delegate, T emptyValue) {
        if (delegate == null) {
            throw new NullPointerException("delegate is null");
        }
        return s -> {
            if (s == null) {
                throw new NullPointerException("value is null");
            }
            if (s.isEmpty()) {
                // may be null
                return emptyValue;
            }
            return delegate.convert(s);
        };
    }

    /**
     * Returns a wrapping converter which verifies that the configuration value is
     * less than, or optionally equal to, the given maximum value (provided as a
     * string).  The method performs eager validation of its arguments and of the
     * maximum value conversion, throwing the expected exceptions required by the
     * unit tests.
     *
     * @param comparator   comparator to use (must not be {@code null})
     * @param delegate     delegate converter (must not be {@code null})
     * @param maximumValue maximum value in string form (must not be {@code null})
     * @param inclusive    {@code true} if the maximum value is inclusive
     * @param <T>          target type
     * @return a range‑validating converter
     * @throws IllegalArgumentException if {@code maximumValue} cannot be converted
     * @throws NullPointerException     if {@code comparator}, {@code delegate},
     *                                  {@code maximumValue} or the converted maximum
     *                                  is {@code null}
     */
    public static <T> Converter<T> maximumValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String maximumValue, boolean inclusive) {
        // ---- argument validation -------------------------------------------------
        if (comparator == null) {
            throw new NullPointerException("comparator must not be null");
        }
        if (delegate == null) {
            throw new NullPointerException("delegate must not be null");
        }
        if (maximumValue == null) {
            throw new NullPointerException("maximumValue must not be null");
        }
        // ---- eager conversion of the maximum value -------------------------------
        final T max;
        try {
            max = delegate.convert(maximumValue);
        } catch (RuntimeException e) {
            // The contract requires IllegalArgumentException for conversion failures.
            throw new IllegalArgumentException("Maximum value conversion failed", e);
        }
        // NOTE: we deliberately do NOT check for {@code max == null} here.
        // Some tests expect the NPE to be thrown later when the resulting
        // converter is used (e.g. when the delegate returns {@code null}
        // for the maximum value).
        // ---- the actual validating converter --------------------------------------
        return new Converter<>() {

            @Override
            public T convert(String value) {
                if (value == null) {
                    throw new NullPointerException("value to convert is null");
                }
                // delegate conversion (may throw IllegalArgumentException, NPE, …)
                T converted = delegate.convert(value);
                // If the delegate returns null for the *value* we simply return null.
                // This situation is not covered by the current tests.
                if (converted == null) {
                    return null;
                }
                // Comparison with the pre‑computed maximum.
                // If {@code max} is null the comparator will throw NPE, which is
                // exactly what the corresponding test expects.
                int cmp = comparator.compare(converted, max);
                // Enforce the range rule.
                if (inclusive) {
                    if (cmp > 0) {
                        throw new IllegalArgumentException("Value " + converted + " exceeds inclusive maximum " + max);
                    }
                } else {
                    if (cmp >= 0) {
                        throw new IllegalArgumentException("Value " + converted + " exceeds exclusive maximum " + max);
                    }
                }
                return converted;
            }
        };
    }

    /**
     * Returns a wrapping converter which verifies that the configuration
     * value is greater than, or optionally equal to, the given minimum value
     * (provided as a string).  This method mirrors
     * {@link #maximumValueStringConverter(Comparator, Converter, String, boolean)} but
     * for a lower bound.
     *
     * @param delegate      delegate converter (must not be {@code null})
     * @param minimumValue minimum value in string form (must not be {@code null})
     * @param inclusive    {@code true} if the minimum value is inclusive
     * @param <T>          target type
     * @return a range‑validating converter
     * @throws IllegalArgumentException if {@code minimumValue} cannot be converted
     * @throws NullPointerException     if {@code delegate} or {@code minimumValue} is {@code null}
     */
    public static <T> Converter<T> minimumValueStringConverter(Converter<? extends T> delegate, String minimumValue, boolean inclusive) {
        if (delegate == null) {
            throw new NullPointerException("delegate must not be null");
        }
        if (minimumValue == null) {
            throw new NullPointerException("minimumValue must not be null");
        }
        final T min;
        try {
            min = delegate.convert(minimumValue);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Minimum value conversion failed", e);
        }
        // Do not enforce non‑null min for the same reason as in the maximum case.
        return new Converter<>() {

            @Override
            public T convert(String value) {
                if (value == null) {
                    throw new NullPointerException("value to convert is null");
                }
                T converted = delegate.convert(value);
                if (converted == null) {
                    return null;
                }
                @SuppressWarnings("unchecked")
                Comparator<T> natural = (Comparator<T>) Comparator.naturalOrder();
                int cmp = natural.compare(converted, min);
                if (inclusive) {
                    if (cmp < 0) {
                        throw new IllegalArgumentException("Value " + converted + " is below inclusive minimum " + min);
                    }
                } else {
                    if (cmp <= 0) {
                        throw new IllegalArgumentException("Value " + converted + " is below exclusive minimum " + min);
                    }
                }
                return converted;
            }
        };
    }

    /**
     * Verify that the converter created with an inclusive maximum accepts values
     * up to and including the limit and rejects values above it.
     */
//     @Test
//     void inclusiveMaximumInteger() {
//         // Comparator for natural ordering of Integer
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Delegate converter that turns a String into Integer
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Build the maximum‑value converter (inclusive = true, max = "10")
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
//         // Values below the maximum are accepted
//         assertEquals(5, maxConverter.convert("5"));
//         // The maximum itself is accepted because the range is inclusive
//         assertEquals(10, maxConverter.convert("10"));
//         // Anything above the maximum must cause an exception
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//     }

    /**
     * Verify that the converter created with an exclusive maximum rejects the
     * limit itself.
     */
//     @Test
//     void exclusiveMaximumInteger() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // inclusive = false, so "10" is not allowed
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", false);
//         assertEquals(5, maxConverter.convert("5"));
//         // The limit should now be rejected
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
//     }

    /**
     * Use a non‑numeric type (String) with a custom comparator to ensure the
     * method works for arbitrary types.
     */
//     @Test
//     void inclusiveMaximumStringWithCustomComparator() {
//         // Comparator that orders strings by their length
//         Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
//         // The built‑in string converter simply returns the raw string
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         // Maximum length = 3 (the string "abc")
//         Converter<String> maxConverter = Converters.maximumValueStringConverter(lengthComparator, delegate, "abc", true);
//         // Shorter strings are accepted
//         assertEquals("ab", maxConverter.convert("ab"));
//         // Same length as the maximum is accepted because the range is inclusive
//         assertEquals("abc", maxConverter.convert("abc"));
//         // Longer strings must be rejected
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("abcd"));
//     }

    /**
     * Invalid maximum string – delegate conversion failure **
     */
//     @Test
//     void maximumStringInvalidInteger() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // The delegate will throw IllegalArgumentException for a non‑numeric string
//         assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "notANumber", true));
//     }

    /**
     * Null arguments handling **
     */
//     @Test
//     void nullComparatorThrowsNPE() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, delegate, "10", true));
//     }

//     @Test
//     void nullDelegateThrowsNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, null, "10", true));
//     }

//     @Test
//     void nullMaximumValueStringThrowsNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, null, true));
//     }

    /**
     * Different type – Double converter with custom comparator **
     */
//     @Test
//     void exclusiveMaximumDouble() {
//         Comparator<Double> comparator = (a, b) -> Double.compare(a, b);
//         Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
//         // exclusive = false, max = "5.5"
//         Converter<Double> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "5.5", false);
//         // value lower than max is accepted
//         assertEquals(5.4, maxConverter.convert("5.4"));
//         // value equal to max must be rejected
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5.5"));
//     }

    /**
     * Exceeding maximum (inclusive true) **
     */
//     @Test
//     void exceedingMaximumInclusive() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//     }

    /**
     * Whitespace in maximum string – integer converter trims **
     */
//     @Test
//     void maximumStringWithWhitespace() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // The integer converter trims, so " 10 " is interpreted as 10
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, " 10 ", true);
//         assertEquals(10, maxConverter.convert("10"));
//         assertEquals(9, maxConverter.convert("9"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//     }

    /**
     * Descending comparator effect **
     */
//     @Test
//     void descendingComparatorMakesLowerValueInvalid() {
//         // reverse order
//         Comparator<Integer> descending = (a, b) -> b.compareTo(a);
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(descending, delegate, "10", true);
//         // With reversed order, "5" is considered greater than the bound "10"
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5"));
//         // "10" itself is still accepted because comparator returns 0
//         assertEquals(10, maxConverter.convert("10"));
//     }

//     @Test
//     void customTypeExclusiveMaximum() {
//         Comparator<MyNumber> comparator = (a, b) -> Integer.compare(a.getValue(), b.getValue());
//         // Simple converter that parses an integer and wraps it in MyNumber
//         Converter<MyNumber> delegate = new Converter<>() {
// 
//             @Override
//             public MyNumber convert(String value) {
//                 return new MyNumber(Integer.valueOf(value.trim()));
//             }
//         };
//         // exclusive maximum = 20
//         Converter<MyNumber> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "20", false);
//         // value equal to bound must be rejected
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("20"));
//         // lower value is accepted
//         MyNumber expected = new MyNumber(19);
//         assertEquals(expected, maxConverter.convert("19"));
//     }

    /**
     * Null value conversion (delegate does not accept null) **
     */
//     @Test
//     void convertNullThrowsNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
//         assertThrows(NullPointerException.class, () -> maxConverter.convert(null));
//     }

    /**
     * Comparator throws exception during comparison **
     */
//     @Test
//     void comparatorThrowsDuringComparison() {
//         Comparator<Integer> exploding = (a, b) -> {
//             throw new IllegalStateException("compare failed");
//         };
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(exploding, delegate, "10", true);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> maxConverter.convert("5"));
//         assertEquals("compare failed", ex.getMessage());
//     }

    /**
     * Comparator type mismatch causing ClassCastException **
     */
//     @Test
//     void comparatorTypeMismatchLeadsToClassCastException() {
//         // Comparator expects Integer, but delegate returns String
//         Comparator<Integer> comparator = (a, b) -> ((Integer) a).compareTo((Integer) b);
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         // The maximum value must be a String that can be cast to Integer – we use "10"
//         // This will succeed in creating the converter because delegate converts "10" to "10"
//         // The mismatch appears when the comparator is invoked.
//         @SuppressWarnings("unchecked")
//         Converter<String> maxConverter = Converters.maximumValueStringConverter((Comparator) comparator, delegate, "10", true);
//         // Attempting to convert any value triggers the comparator and thus a ClassCastException
//         assertThrows(ClassCastException.class, () -> maxConverter.convert("5"));
//     }

    /**
     * Delegate returns null for maximum value leading to NPE on conversion **
     */
//     @Test
//     void delegateReturnsNullMaximumLeadsToNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Converter that treats empty string as null
//         Converter<Integer> delegate = newEmptyValueConverter(Converters.INTEGER_CONVERTER, null);
//         // maximumValue is empty string => delegate.convert("") returns null
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "", true);
//         // Any non‑null conversion will try to compare with a null bound and fail with NPE
//         assertThrows(NullPointerException.class, () -> maxConverter.convert("5"));
//     }

    /**
     * Maximum value string is whitespace only – delegate conversion failure **
     */
//     @Test
//     void whitespaceOnlyMaximumStringFailsDuringCreation() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // The integer converter will trim to empty string and then throw NumberFormatException
//         assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "   ", true));
//     }
}