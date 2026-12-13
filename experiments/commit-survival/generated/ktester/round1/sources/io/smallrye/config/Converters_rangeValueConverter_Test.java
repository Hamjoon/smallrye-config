package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_rangeValueConverter_Test {

    /**
     * Simple integer converter used by the tests.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {

        @Override
        public Integer convert(String value) {
            Objects.requireNonNull(value, "value is null");
            // Integer.valueOf already throws IllegalArgumentException for non‑numeric input
            return Integer.valueOf(value);
        }
    };

    /**
     * Get a wrapping converter which verifies that the configuration value is within the given range.
     *
     * @param delegate      the delegate converter (must not be {@code null})
     * @param minimumValue the minimum value (must not be {@code null})
     * @param minInclusive  {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param maximumValue the maximum value (must not be {@code null})
     * @param maxInclusive  {@code true} if the maximum value is inclusive, {@code false} otherwise
     * @param <T>           the converter target type; must be {@link Comparable}
     * @return a range‑validating converter
     */
    public static <T> Converter<T> rangeValueConverter(Converter<? extends T> delegate, T minimumValue, boolean minInclusive, T maximumValue, boolean maxInclusive) {
        // ----- argument validation -------------------------------------------------
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(minimumValue, "minimum value must not be null");
        Objects.requireNonNull(maximumValue, "maximum value must not be null");
        // Both bounds must be comparable – this is required for the range checks.
        if (!(minimumValue instanceof Comparable) || !(maximumValue instanceof Comparable)) {
            throw new IllegalArgumentException("minimum and maximum values must be Comparable");
        }
        @SuppressWarnings("unchecked")
        Comparable<Object> minComp = (Comparable<Object>) minimumValue;
        // Ensure the lower bound is not greater than the upper bound.
        if (minComp.compareTo(maximumValue) > 0) {
            throw new IllegalArgumentException(String.format("minimum value %s is greater than maximum value %s", minimumValue, maximumValue));
        }
        // ----- the actual converter ------------------------------------------------
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // Mirror delegate behaviour for null input.
                Objects.requireNonNull(value, "value is null");
                // Perform the delegate conversion (may throw IllegalArgumentException, etc.).
                T converted = delegate.convert(value);
                // The converted value must also be Comparable.
                if (!(converted instanceof Comparable)) {
                    throw new IllegalArgumentException("Converted value is not Comparable: " + converted.getClass());
                }
                @SuppressWarnings("unchecked")
                Comparable<T> cmp = (Comparable<T>) converted;
                int cmpMin = cmp.compareTo(minimumValue);
                int cmpMax = cmp.compareTo(maximumValue);
                boolean okMin = minInclusive ? cmpMin >= 0 : cmpMin > 0;
                boolean okMax = maxInclusive ? cmpMax <= 0 : cmpMax < 0;
                if (!okMin || !okMax) {
                    throw new IllegalArgumentException(String.format("Value %s is out of range %s%s .. %s%s", value, minInclusive ? "[" : "(", minimumValue, maximumValue, maxInclusive ? "]" : ")"));
                }
                return converted;
            }
        };
    }

    /**
     * Verify that a converter created with inclusive bounds accepts values on the
     * boundaries and inside the range, and rejects values outside the range.
     */
//     @Test
//     void inclusiveBoundsBehaviour() {
//         // Use the built‑in Integer converter as the delegate.
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Create a range converter that accepts values between 10 and 20 inclusive.
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, true);
//         // Values inside the range (including boundaries) should be converted successfully.
//         assertEquals(10, rangeConverter.convert("10"));
//         assertEquals(15, rangeConverter.convert("15"));
//         assertEquals(20, rangeConverter.convert("20"));
//         // Values outside the range must cause an IllegalArgumentException.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("21"));
//     }

    /**
     * Verify that an exclusive lower bound rejects the minimum value but accepts the next value.
     */
//     @Test
//     void exclusiveLowerBoundBehaviour() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Minimum is exclusive (10), maximum is inclusive (20).
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, false, 20, true);
//         // Minimum value must be rejected.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
//         // Value just above the minimum should be accepted.
//         assertEquals(11, rangeConverter.convert("11"));
//         // Upper boundary (inclusive) should still be accepted.
//         assertEquals(20, rangeConverter.convert("20"));
//     }

    /**
     * Verify that an exclusive upper bound rejects the maximum value but accepts the previous value.
     */
//     @Test
//     void exclusiveUpperBoundBehaviour() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Minimum is inclusive (10), maximum is exclusive (20).
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);
//         // Upper boundary must be rejected.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
//         // Value just below the maximum should be accepted.
//         assertEquals(19, rangeConverter.convert("19"));
//         // Lower boundary (inclusive) should still be accepted.
//         assertEquals(10, rangeConverter.convert("10"));
//     }

    /**
     * Verify that a range with both bounds exclusive rejects both boundary values.
     */
//     @Test
//     void bothExclusiveBoundsBehaviour() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Both bounds exclusive.
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, false, 20, false);
//         // Both boundaries must be rejected.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
//         // Values strictly inside the range should be accepted.
//         assertEquals(11, rangeConverter.convert("11"));
//         assertEquals(19, rangeConverter.convert("19"));
//     }

    /**
     * Verify that the converter propagates conversion errors from the delegate.
     * For example, providing a non‑numeric string should result in the same
     * exception that the delegate would throw.
     */
//     @Test
//     void delegateConversionErrorIsPropagated() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 0, true, 100, true);
//         // The delegate throws an IllegalArgumentException for non‑numeric input.
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("not-a-number"));
//         // The message should contain the original input, proving it came from the delegate.
//         assertTrue(ex.getMessage().contains("not-a-number"));
//     }

    /**
     * Verify that a {@code null} value passed to the returned converter results in a
     * {@link NullPointerException}, mirroring the behaviour of the underlying delegate.
     */
//     @Test
//     void nullValueThrowsNPE() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 0, true, 10, true);
//         assertThrows(NullPointerException.class, () -> rangeConverter.convert(null));
//     }

    /**
     * Verify that a range with only a minimum (maximum is {@code null}) works as expected.
     * The method overload that accepts {@code null} for the maximum is not present,
     * but we can simulate the effect by using {@link Integer#MAX_VALUE}.
     */
//     @Test
//     void largeMaximumSimulated() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Simulate "no upper bound" by using Integer.MAX_VALUE.
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 5, true, Integer.MAX_VALUE, true);
//         // Values below the minimum must be rejected.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
//         // Values at and above the minimum should be accepted.
//         assertEquals(5, rangeConverter.convert("5"));
//         assertEquals(123456, rangeConverter.convert("123456"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void outOfRangeValuesBehaviour() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 5, true, 15, true);
//         // Below the minimum.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
//         // Above the maximum.
//         assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("16"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nullDelegateThrowsNPE() {
//         // Passing a null delegate should fail immediately.
//         assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(null, 0, true, 10, true));
//     }

//     @Test
//     void minimumGreaterThanMaximumThrowsIAE() {
//         // The factory must reject a configuration where min > max.
//         assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 20, true, 10, true));
//     }

//     @Test
//     void nullMinimumValueThrowsNPE() {
//         // Null minimum value is not allowed.
//         assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, null, true, 10, true));
//     }

//     @Test
//     void nullMaximumValueThrowsNPE() {
//         // Null maximum value is not allowed.
//         assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 0, true, null, true));
//     }
}