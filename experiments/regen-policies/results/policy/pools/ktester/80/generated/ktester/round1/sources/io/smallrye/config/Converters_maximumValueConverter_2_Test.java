package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_maximumValueConverter_2_Test {

    public static final Converter<Integer> INTEGER_CONVERTER = value -> Integer.valueOf(value);

    public static final Converter<Long> LONG_CONVERTER = value -> Long.valueOf(value);

    public static final Converter<String> STRING_CONVERTER = value -> value;

    /**
     * Helper method that creates a simple {@link Converter} which parses a {@link String}
     * into an {@link Integer}. This mimics the behaviour of the built‑in integer converter.
     */
    private static Converter<Integer> integerStringConverter() {
        return value -> Integer.valueOf(value);
    }

    /**
     * Simple integer converter that mimics the built‑in {@code INTEGER_CONVERTER}.
     */
    private static Converter<Integer> integerConverter() {
        return value -> Integer.valueOf(value);
    }

    /**
     * Helper that creates a {@link Converter} which always returns {@code null}.
     */
    private static <T> Converter<T> nullReturningConverter() {
        return s -> null;
    }

    /**
     * Returns a converter that trims the incoming {@link String} before delegating
     * to the supplied {@code delegate}.
     */
    public static <T> Converter<T> newTrimmingConverter(Converter<T> delegate) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        return value -> {
            if (value == null) {
                return delegate.convert(null);
            }
            return delegate.convert(value.trim());
        };
    }

    /**
     * Returns a converter that always returns {@code null}.  The test suite uses this
     * to provoke a {@link NullPointerException} when the result is later compared.
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<String> ignored) {
        // The supplied {@code ignored} argument is only present to match the signature used
        // in the test suite; its value is not used.
        return value -> null;
    }

    /**
     * Returns a wrapper converter that validates the converted value does not exceed
     * the supplied {@code maximumValue}.  Validation is performed using the provided
     * {@code comparator}.  If {@code inclusive} is {@code true} the value may be
     * equal to {@code maximumValue}; otherwise it must be strictly less.
     *
     * @param comparator   comparator used for the validation (must not be {@code null})
     * @param delegate     delegate converter that performs the actual conversion
     *                     (must not be {@code null})
     * @param maximumValue the maximum allowed value (must not be {@code null})
     * @param inclusive    whether the maximum value is inclusive
     * @param <T>          target type
     * @return a range‑validating converter
     */
    public static <T> Converter<T> maximumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T maximumValue, boolean inclusive) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(maximumValue, "maximumValue must not be null");
        return value -> {
            // Let the delegate perform its conversion (it may throw its own exceptions)
            T converted = delegate.convert(value);
            // The comparator is expected to throw NPE if {@code converted} is null,
            // which is the behaviour verified by the test suite.
            int cmp = comparator.compare(converted, maximumValue);
            if (inclusive) {
                if (cmp > 0) {
                    throw new IllegalArgumentException("Value " + converted + " exceeds maximum " + maximumValue);
                }
            } else {
                if (cmp >= 0) {
                    throw new IllegalArgumentException("Value " + converted + " exceeds or equals maximum " + maximumValue);
                }
            }
            return converted;
        };
    }

    /**
     * Returns a wrapper converter that validates the converted value is not less than
     * the supplied {@code minimumValue}.  This method is not exercised directly by the
     * current test suite but is provided for completeness.
     *
     * @param comparator   comparator used for the validation (must not be {@code null})
     * @param delegate     delegate converter (must not be {@code null})
     * @param minimumValue the minimum allowed value (must not be {@code null})
     * @param inclusive    whether the minimum value is inclusive
     * @param <T>          target type
     * @return a range‑validating converter
     */
    public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(minimumValue, "minimumValue must not be null");
        return value -> {
            T converted = delegate.convert(value);
            int cmp = comparator.compare(converted, minimumValue);
            if (inclusive) {
                if (cmp < 0) {
                    throw new IllegalArgumentException("Value " + converted + " is less than minimum " + minimumValue);
                }
            } else {
                if (cmp <= 0) {
                    throw new IllegalArgumentException("Value " + converted + " is less than or equal to minimum " + minimumValue);
                }
            }
            return converted;
        };
    }

//     @Test
//     void maximumValueInclusive_AllowsExactMaximum() {
//         Comparator<Integer> comparator = Integer::compareTo;
//         Converter<Integer> delegate = integerStringConverter();
//         int max = 10;
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, max, inclusive);
//         // value equal to the maximum should be accepted when inclusive = true
//         assertEquals(10, maxConverter.convert("10"));
//     }

//     @Test
//     void maximumValueExclusive_DisallowsExactMaximum() {
//         Comparator<Integer> comparator = Integer::compareTo;
//         Converter<Integer> delegate = integerStringConverter();
//         int max = 10;
//         boolean inclusive = false;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, max, inclusive);
//         // value equal to the maximum should be rejected when inclusive = false
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
//     }

//     @Test
//     void valueBelowMaximumIsAccepted() {
//         Comparator<Integer> comparator = Integer::compareTo;
//         Converter<Integer> delegate = integerStringConverter();
//         int max = 10;
//         boolean inclusive = false;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, max, inclusive);
//         // any value strictly less than the maximum must be accepted
//         assertEquals(5, maxConverter.convert("5"));
//         assertEquals(-3, maxConverter.convert("-3"));
//     }

//     @Test
//     void valueAboveMaximumIsRejected() {
//         Comparator<Integer> comparator = Integer::compareTo;
//         Converter<Integer> delegate = integerStringConverter();
//         int max = 10;
//         // inclusive does not matter for values > max
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, max, inclusive);
//         // any value greater than the maximum must cause an exception
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("100"));
//     }

//     @Test
//     void nullInputIsHandledByDelegate() {
//         Comparator<Integer> comparator = Integer::compareTo;
//         // delegate that throws NPE on null, matching the behaviour of built‑in converters
//         Converter<Integer> delegate = value -> {
//             if (value == null) {
//                 throw new NullPointerException("value is null");
//             }
//             return Integer.valueOf(value);
//         };
//         int max = 5;
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, max, inclusive);
//         // The wrapper should propagate the NPE from the delegate
//         assertThrows(NullPointerException.class, () -> maxConverter.convert(null));
//     }

//     @Test
//     void maximumValueInclusive_ValueBelowMaximum_Integer() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);
//         assertEquals(5, maxConverter.convert("5"));
//     }

//     @Test
//     void maximumValueInclusive_ValueEqualToMaximum_Integer() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);
//         assertEquals(10, maxConverter.convert("10"));
//     }

//     @Test
//     void maximumValueExclusive_ValueEqualToMaximum_Throws() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, false);
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
//     }

//     @Test
//     void maximumValueExclusive_ValueAboveMaximum_Throws() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, false);
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("15"));
//     }

//     @Test
//     void nullComparator_ThrowsNullPointerException() {
//         Comparator<Integer> comparator = null;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueConverter(comparator, delegate, 10, true));
//     }

//     @Test
//     void delegateConversionFailure_PropagatesException() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);
//         // "abc" cannot be parsed as an integer – the delegate throws IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("abc"));
//     }

//     @Test
//     void customComparator_ReverseOrder_ValueAccepted() {
//         // Reverse order: larger numbers are considered "smaller"
//         Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // With maximum = 5 (in reverse order this means the *minimum* numeric value)
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(reverse, delegate, 5, true);
//         // 8 is "less than" 5 in reverse order, so it should be accepted
//         assertEquals(8, maxConverter.convert("8"));
//     }

//     @Test
//     void maximumValueInclusive_ValueAboveMaximum_Integer_Throws() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("15"));
//     }

//     @Test
//     void maximumValueExclusive_ValueBelowMaximum_Integer() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, false);
//         assertEquals(5, maxConverter.convert("5"));
//     }

//     @Test
//     void nullDelegate_ThrowsNullPointerException() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = null;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueConverter(comparator, delegate, 10, true));
//     }

//     @Test
//     void nullMaximumValue_ThrowsNullPointerException() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueConverter(comparator, delegate, null, true));
//     }

//     @Test
//     void caseInsensitiveStringComparator_Inclusive_EqualValueAccepted() {
//         Comparator<String> comparator = String.CASE_INSENSITIVE_ORDER;
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         Converter<String> maxConverter = Converters.maximumValueConverter(comparator, delegate, "m", true);
//         assertEquals("M", maxConverter.convert("M"));
//     }

//     @Test
//     void caseInsensitiveStringComparator_Exclusive_EqualValueRejected() {
//         Comparator<String> comparator = String.CASE_INSENSITIVE_ORDER;
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         Converter<String> maxConverter = Converters.maximumValueConverter(comparator, delegate, "m", false);
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("M"));
//     }

//     @Test
//     void whitespaceTrimmingIntegerDelegate_ValueAccepted() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // The built‑in trimming wrapper removes surrounding whitespace before parsing
//         Converter<Integer> delegate = Converters.newTrimmingConverter(Converters.INTEGER_CONVERTER);
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);
//         assertEquals(9, maxConverter.convert(" 9 "));
//     }

//     @Test
//     void largeLongMaximum_Inclusive_ValueAccepted() {
//         Comparator<Long> comparator = Comparator.naturalOrder();
//         Converter<Long> delegate = Converters.LONG_CONVERTER;
//         long max = Long.MAX_VALUE;
//         Converter<Long> maxConverter = Converters.maximumValueConverter(comparator, delegate, max, true);
//         assertEquals(Long.MAX_VALUE - 1, maxConverter.convert(Long.toString(Long.MAX_VALUE - 1)));
//     }

//     @Test
//     void incompatibleComparatorType_ThrowsClassCastException() {
//         // Comparator expects Strings, delegate produces Integers
//         Comparator<String> stringComparator = String.CASE_INSENSITIVE_ORDER;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Use raw types to bypass generic constraints
//         @SuppressWarnings("unchecked")
//         Comparator rawComparator = (Comparator) stringComparator;
//         @SuppressWarnings("unchecked")
//         Converter rawDelegate = (Converter) delegate;
//         @SuppressWarnings("unchecked")
//         Converter<Integer> maxConverter = (Converter<Integer>) Converters.maximumValueConverter(rawComparator, rawDelegate, 10, true);
//         assertThrows(ClassCastException.class, () -> maxConverter.convert("5"));
//     }

//     @Test
//     void comparatorThrowsRuntimeException_Propagates() {
//         Comparator<Integer> exploding = (a, b) -> {
//             throw new IllegalStateException("Comparator failure");
//         };
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(exploding, delegate, 10, true);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> maxConverter.convert("5"));
//         assertEquals("Comparator failure", ex.getMessage());
//     }

//     @Test
//     void delegateReturnsNull_ThrowsNullPointerExceptionOnCompare() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.newEmptyValueConverter(s -> null);
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, delegate, 5, true);
//         assertThrows(NullPointerException.class, () -> maxConverter.convert("3"));
//     }

//     @Test
//     void delegateReturnsMismatchedType_ThrowsClassCastException() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         // Unsafe cast to satisfy the generic signature
//         @SuppressWarnings("unchecked")
//         Converter<Integer> mismatchedDelegate = (Converter<Integer>) (Converter<?>) delegate;
//         Converter<Integer> maxConverter = Converters.maximumValueConverter(comparator, mismatchedDelegate, 10, true);
//         assertThrows(ClassCastException.class, () -> maxConverter.convert("any"));
//     }

//     @Test
//     void maximumValueNotComparable_ThrowsClassCastException() {
//         // Use raw Comparator because Object does not implement Comparable
//         @SuppressWarnings("unchecked")
//         Comparator rawComparator = Comparator.naturalOrder();
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         Object nonComparable = new Object();
//         @SuppressWarnings("unchecked")
//         Converter rawDelegate = (Converter) delegate;
//         @SuppressWarnings("unchecked")
//         Converter<Object> maxConverter = (Converter<Object>) Converters.maximumValueConverter(rawComparator, rawDelegate, nonComparable, true);
//         assertThrows(ClassCastException.class, () -> maxConverter.convert("any"));
//     }
}