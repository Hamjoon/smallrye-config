package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

class Converters_rangeValueConverter_Test {

    /**
     * Simple delegate that converts a {@link String} to {@link Integer}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = s -> Integer.valueOf(s);

//     private static Stream<Arguments> basicWithinRangeProvider() {
//         return Stream.of(Arguments.of("Value 5 lies strictly between the inclusive lower bound 3 and the exclusive upper bound 10", Converters.INTEGER_CONVERTER, 3, true, 10, false, "5", "5"));
//     }

//     private static Stream<Arguments> lowerBoundaryProvider() {
//         return Stream.of(// inclusive lower bound – should succeed
//         Arguments.of("Value equals the inclusive lower bound; conversion should be accepted.", Converters.INTEGER_CONVERTER, 3, true, 10, false, "3", null), // exclusive lower bound – should fail
//         Arguments.of("Value equals the lower bound but the bound is exclusive; conversion must fail.", Converters.INTEGER_CONVERTER, 3, false, 10, false, "3", IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> upperBoundaryProvider() {
//         return Stream.of(// inclusive upper bound – should succeed
//         Arguments.of("Value equals the inclusive upper bound; conversion should succeed.", Converters.INTEGER_CONVERTER, 3, true, 10, true, "10", null), // exclusive upper bound – should fail
//         Arguments.of("Value equals the upper bound but the bound is exclusive; conversion must fail.", Converters.INTEGER_CONVERTER, 3, true, 10, false, "10", IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> outOfRangeProvider() {
//         return Stream.of(Arguments.of("Value below the lower bound; conversion must be rejected.", Converters.INTEGER_CONVERTER, 3, true, 10, true, "2"), Arguments.of("Value above the upper bound; conversion must be rejected.", Converters.INTEGER_CONVERTER, 3, true, 10, true, "11"));
//     }

//     private static Stream<Arguments> unboundedSidesProvider() {
//         return Stream.of(// No lower bound (null minimum)
//         Arguments.of("No lower bound (null minimum); any negative value should be accepted as long as it is ≤ upper bound.", Converters.INTEGER_CONVERTER, null, false, 10, true, "-1000", "-1000"), // No upper bound (null maximum)
//         Arguments.of("No upper bound (null maximum); any value ≥ lower bound should be accepted.", Converters.INTEGER_CONVERTER, 5, true, null, false, "1000", "1000"));
//     }

//     private static Stream<Arguments> exclusiveEqualBoundsProvider() {
//         return Stream.of(// both exclusive – no value can satisfy
//         Arguments.of("Both bounds are equal (5) but both are exclusive; no value can satisfy the range.", Converters.INTEGER_CONVERTER, 5, false, 5, false), // lower inclusive, upper exclusive – still impossible
//         Arguments.of("Lower bound inclusive, upper bound exclusive with identical values (5) yields an impossible range.", Converters.INTEGER_CONVERTER, 5, true, 5, false), // lower exclusive, upper inclusive – still impossible
//         Arguments.of("Lower bound exclusive, upper bound inclusive with identical values (5) also creates an impossible range.", Converters.INTEGER_CONVERTER, 5, false, 5, true));
//     }

    /**
     * Get a wrapping converter which verifies that the configuration value is within the given range.
     *
     * @param delegate    the delegate converter (must not be {@code null})
     * @param min         the minimum value (may be {@code null} for an unbounded lower side)
     * @param minInclusive {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param max         the maximum value (may be {@code null} for an unbounded upper side)
     * @param maxInclusive {@code true} if the maximum value is inclusive, {@code false} otherwise
     * @param <T>         the converter target type; must be {@link Comparable}
     * @return a range‑validating converter
     */
    public static <T extends Comparable<? super T>> Converter<T> rangeValueConverter(Converter<? extends T> delegate, T min, boolean minInclusive, T max, boolean maxInclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        // Validate the range definition itself
        if (min != null && max != null) {
            int cmp = min.compareTo(max);
            if (cmp > 0) {
                throw new IllegalArgumentException("Invalid range: minimum value [" + min + "] is greater than maximum value [" + max + "]");
            }
            // When the bounds are equal the range is only valid if both sides are inclusive
            if (cmp == 0 && !(minInclusive && maxInclusive)) {
                throw new IllegalArgumentException("Invalid range: equal bounds [" + min + "] but not both inclusive");
            }
        }
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                T result = delegate.convert(value);
                if (result == null) {
                    return null;
                }
                // Lower bound check
                if (min != null) {
                    int c = result.compareTo(min);
                    if (c < 0 || (c == 0 && !minInclusive)) {
                        throw new IllegalArgumentException("Value [" + result + "] is less than the allowed minimum [" + min + "]");
                    }
                }
                // Upper bound check
                if (max != null) {
                    int c = result.compareTo(max);
                    if (c > 0 || (c == 0 && !maxInclusive)) {
                        throw new IllegalArgumentException("Value [" + result + "] is greater than the allowed maximum [" + max + "]");
                    }
                }
                return result;
            }
        };
    }

    /**
     * Convenience overload that only checks a minimum value.
     *
     * @param delegate     the delegate converter (must not be {@code null})
     * @param minimumValue the minimum value (must not be {@code null})
     * @param inclusive    {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param <T>          the converter target type; must be {@link Comparable}
     * @return a minimum‑validating converter
     */
    public static <T extends Comparable<? super T>> Converter<T> minimumValueConverter(Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(minimumValue, "minimumValue must not be null");
        return value -> {
            T result = delegate.convert(value);
            int cmp = result.compareTo(minimumValue);
            if (cmp < 0 || (cmp == 0 && !inclusive)) {
                throw new IllegalArgumentException("Value [" + result + "] is less than the allowed minimum [" + minimumValue + "]");
            }
            return result;
        };
    }

    /**
     * Verify that a value inside an inclusive range is accepted.
     */
//     @Test
//     void inclusiveRangeAcceptsValueWithinBounds() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, true);
//         Integer result = rangeConverter.convert("15");
//         Assertions.assertEquals(15, result);
//     }

    /**
     * Verify that a value equal to the lower bound is rejected when the lower bound is exclusive.
     */
//     @Test
//     void exclusiveLowerBoundRejectsEqualValue() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, false, 20, true);
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
//     }

    /**
     * Verify that a value equal to the upper bound is rejected when the upper bound is exclusive.
     */
//     @Test
//     void exclusiveUpperBoundRejectsEqualValue() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
//     }

    /**
     * Verify that values outside the range are rejected regardless of inclusivity flags.
     */
//     @Test
//     void outOfRangeValuesAreRejected() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, true);
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("5"));
//         Assertions.assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("25"));
//     }

    /**
     * Verify that the delegate converter is still used for the actual conversion.
     * Here we use a String delegate that simply returns the original string.
     */
//     @Test
//     void delegateIsUsedForConversion() {
//         Converter<String> identity = s -> s;
//         Converter<String> rangeConverter = Converters.rangeValueConverter(identity, "b", true, "d", true);
//         String result = rangeConverter.convert("c");
//         Assertions.assertEquals("c", result);
//     }

    // ------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicWithinRangeProvider")
//     void rangeValueConverter_basicWithinRange(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, String expected) {
//         Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
//         Integer result = range.convert(input);
//         Assertions.assertEquals(Integer.valueOf(expected), result);
//     }

    // ------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("lowerBoundaryProvider")
//     void rangeValueConverter_lowerBoundaryInclusive(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Class<? extends Throwable> expectedException) {
//         Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
//         if (expectedException == null) {
//             Integer result = range.convert(input);
//             Assertions.assertEquals(Integer.valueOf(input), result);
//         } else {
//             Assertions.assertThrows(expectedException, () -> range.convert(input));
//         }
//     }

    // ------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("upperBoundaryProvider")
//     void rangeValueConverter_upperBoundaryInclusive(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Class<? extends Throwable> expectedException) {
//         Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
//         if (expectedException == null) {
//             Integer result = range.convert(input);
//             Assertions.assertEquals(Integer.valueOf(input), result);
//         } else {
//             Assertions.assertThrows(expectedException, () -> range.convert(input));
//         }
//     }

    // ------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("outOfRangeProvider")
//     void rangeValueConverter_outOfRange(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input) {
//         Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
//         Assertions.assertThrows(IllegalArgumentException.class, () -> range.convert(input), description);
//     }

    // ------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unboundedSidesProvider")
//     void rangeValueConverter_unboundedSides(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, String expected) {
//         Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
//         Integer result = range.convert(input);
//         Assertions.assertEquals(Integer.valueOf(expected), result);
//     }

    // ------------------------------------------------------------------
//     @Test
//     void rangeValueConverter_invalidRangeDefinition() {
//         Assertions.assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 10, true, 5, true));
//     }

    // ------------------------------------------------------------------
//     @Test
//     void rangeValueConverter_nullDelegate() {
//         Assertions.assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(null, 1, true, 5, true));
//     }

    // ------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exclusiveEqualBoundsProvider")
//     void rangeValueConverter_exclusiveEqualBounds(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc) {
//         Assertions.assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(delegate, min, minInc, max, maxInc), description);
//     }
}