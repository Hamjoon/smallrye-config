package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_rangeValueConverter_2_Test {

    /**
     * Simple {@link Converter} that turns a {@link String} into an {@link Integer}.
     * It follows the contract of the MicroProfile Config API: a {@code null}
     * argument results in a {@link NullPointerException}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {

        @Override
        public Integer convert(String value) {
            if (value == null) {
                throw new NullPointerException("value is null");
            }
            return Integer.valueOf(value);
        }
    };

//     private static Stream<Arguments> inclusiveLowerExclusiveUpperProvider() {
//         return Stream.of(Arguments.of(15, "15", 15, "Value 15 is between 10 (inclusive) and 20 (exclusive)"), Arguments.of(20, "20", IllegalArgumentException.class, "Value 20 equals the upper bound but maxInclusive is false"), Arguments.of(10, "10", 10, "Value 10 equals the lower bound and minInclusive is true"), Arguments.of(9, "9", IllegalArgumentException.class, "Value 9 is below the lower bound"));
//     }

//     private static Stream<Arguments> exclusiveLowerInclusiveUpperProvider() {
//         return Stream.of(Arguments.of(15, "15", 15, "Value 15 equals the upper bound and maxInclusive is true"), Arguments.of(5, "5", IllegalArgumentException.class, "Value 5 equals the lower bound but minInclusive is false"), Arguments.of(10, "10", 10, "Value 10 lies strictly inside the range"), Arguments.of(16, "16", IllegalArgumentException.class, "Value 16 exceeds the upper bound"));
//     }

    /**
     * Get a wrapping converter which verifies that the configuration value is
     * within the given range.
     *
     * @param <T>            the target type of the conversion
     * @param comparator     the comparator to use (must not be {@code null})
     * @param delegate       the delegate converter (must not be {@code null})
     * @param minimumValue   the minimum value (may be {@code null} meaning “no lower bound”)
     * @param minInclusive   {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param maximumValue   the maximum value (may be {@code null} meaning “no upper bound”)
     * @param maxInclusive   {@code true} if the maximum value is inclusive, {@code false} otherwise
     * @return a range‑validating converter
     *
     * @throws NullPointerException     if {@code comparator} or {@code delegate} is {@code null}
     * @throws IllegalArgumentException if the supplied bounds are contradictory
     */
    public static <T> Converter<T> rangeValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean minInclusive, T maximumValue, boolean maxInclusive) {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate converter must not be null");
        // If both bounds are present we must ensure they form a valid interval.
        if (minimumValue != null && maximumValue != null) {
            int cmp = comparator.compare(minimumValue, maximumValue);
            if (cmp > 0) {
                throw new IllegalArgumentException("minimumValue (" + minimumValue + ") > maximumValue (" + maximumValue + ")");
            }
            // When the bounds are equal they must not both be exclusive,
            // otherwise no value could ever satisfy the range.
            if (cmp == 0 && (!minInclusive && !maxInclusive)) {
                throw new IllegalArgumentException("equal bounds with both exclusive leaves no valid value");
            }
        }
        // ---- the actual converter ------------------------------------------------
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // delegate conversion (may throw NPE, NumberFormatException, …)
                T result = delegate.convert(value);
                // lower bound check
                if (minimumValue != null) {
                    int cmp = comparator.compare(result, minimumValue);
                    if (cmp < 0 || (cmp == 0 && !minInclusive)) {
                        throw new IllegalArgumentException("Value " + result + " is less than the lower bound " + minimumValue + (minInclusive ? " (inclusive)" : " (exclusive)"));
                    }
                }
                // upper bound check
                if (maximumValue != null) {
                    int cmp = comparator.compare(result, maximumValue);
                    if (cmp > 0 || (cmp == 0 && !maxInclusive)) {
                        throw new IllegalArgumentException("Value " + result + " is greater than the upper bound " + maximumValue + (maxInclusive ? " (inclusive)" : " (exclusive)"));
                    }
                }
                return result;
            }
        };
    }

    /**
     * Verify that a value inside the inclusive range is accepted and returned unchanged.
     */
//     @Test
//     void inclusiveRangeAcceptsBoundaryAndInsideValues() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // converts from String to Integer
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: [10, 20] inclusive
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, true);
//         // inside the range
//         Assertions.assertEquals(15, rangeConverter.convert("15"));
//         // lower boundary (inclusive)
//         Assertions.assertEquals(10, rangeConverter.convert("10"));
//         // upper boundary (inclusive)
//         Assertions.assertEquals(20, rangeConverter.convert("20"));
//     }

    /**
     * Verify that values outside an inclusive range cause an exception.
     */
//     @Test
//     void inclusiveRangeRejectsOutsideValues() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: [10, 20] inclusive
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, true);
//         // below minimum
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
//         // above maximum
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("21"));
//     }

    /**
     * Verify exclusive boundaries: values equal to the limits are rejected,
     * while values strictly inside are accepted.
     */
//     @Test
//     void exclusiveRangeBehaviour() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: (10, 20) exclusive
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, false, 20, false);
//         // inside the range
//         Assertions.assertEquals(15, rangeConverter.convert("15"));
//         // boundaries (exclusive) must fail
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
//     }

    /**
     * Verify that a missing lower bound (null minimum) works as an unbounded minimum.
     */
//     @Test
//     void unboundedMinimum() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: (null, 5]  → only an upper bound
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, null, true, 5, true);
//         // any value ≤ 5 should be accepted
//         Assertions.assertEquals(5, rangeConverter.convert("5"));
//         Assertions.assertEquals(0, rangeConverter.convert("0"));
//         Assertions.assertEquals(-100, rangeConverter.convert("-100"));
//         // greater than 5 must be rejected
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("6"));
//     }

    /**
     * Verify that a missing upper bound (null maximum) works as an unbounded maximum.
     */
//     @Test
//     void unboundedMaximum() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: [5, null) → only a lower bound
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 5, true, null, true);
//         // any value ≥ 5 should be accepted
//         Assertions.assertEquals(5, rangeConverter.convert("5"));
//         Assertions.assertEquals(10, rangeConverter.convert("10"));
//         Assertions.assertEquals(1000, rangeConverter.convert("1000"));
//         // less than 5 must be rejected
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
//     }

    /**
     * Verify that passing a {@code null} value to the returned converter
     * results in a {@link NullPointerException} (consistent with the delegate converters).
     */
//     @Test
//     void nullInputThrowsNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 0, true, 10, true);
//         Assertions.assertThrows(NullPointerException.class, () -> rangeConverter.convert(null));
//     }

    /**
     * Inclusive lower bound / exclusive upper bound scenarios.
     */
//     @ParameterizedTest(name = "{index}: value={0} → {2}")
//     @MethodSource("inclusiveLowerExclusiveUpperProvider")
//     void inclusiveLowerExclusiveUpper(Integer testValue, String inputString, Object expected, String description) {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: [10, 20)  (inclusive lower, exclusive upper)
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, false);
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             Assertions.assertThrows((Class<? extends Throwable>) expected, () -> rangeConverter.convert(inputString), description);
//         } else {
//             Assertions.assertEquals(expected, rangeConverter.convert(inputString), description);
//         }
//     }

    /**
     * Exclusive lower bound / inclusive upper bound scenarios.
     */
//     @ParameterizedTest(name = "{index}: value={0} → {2}")
//     @MethodSource("exclusiveLowerInclusiveUpperProvider")
//     void exclusiveLowerInclusiveUpper(Integer testValue, String inputString, Object expected, String description) {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // range: (5, 15]  (exclusive lower, inclusive upper)
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 5, false, 15, true);
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             Assertions.assertThrows((Class<? extends Throwable>) expected, () -> rangeConverter.convert(inputString), description);
//         } else {
//             Assertions.assertEquals(expected, rangeConverter.convert(inputString), description);
//         }
//     }

//     @Test
//     void nullComparatorShouldThrowNPE() {
//         Comparator<Integer> nullComparator = null;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Assertions.assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(nullComparator, delegate, 0, true, 10, true), "Factory must reject a null comparator");
//     }

//     @Test
//     void nullDelegateShouldThrowNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> nullDelegate = null;
//         Assertions.assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(comparator, nullDelegate, 0, true, 10, true), "Factory must reject a null delegate converter");
//     }

//     @Test
//     void minimumGreaterThanMaximumShouldThrowIAE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Assertions.assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(comparator, delegate, 20, true, 10, true), "minimumValue (20) > maximumValue (10) must be rejected");
//     }

//     @Test
//     void equalBoundsBothExclusiveShouldThrowIAE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Assertions.assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(comparator, delegate, 5, false, 5, false), "Equal bounds with both exclusive leaves no valid value");
//     }

//     @Test
//     void delegateConversionFailureIsPropagated(@Mock Converter<Integer> throwingDelegate) {
//         // Configure the mock to throw NumberFormatException when converting "abc"
//         Mockito.when(throwingDelegate.convert("abc")).thenThrow(new NumberFormatException("Invalid number"));
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Range that would otherwise accept the value
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, throwingDelegate, 0, true, 100, true);
//         // The NumberFormatException must bubble up unchanged
//         Assertions.assertThrows(NumberFormatException.class, () -> rangeConverter.convert("abc"));
//     }
}