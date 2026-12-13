package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converters_rangeValueConverter_Test {

    private static Stream<Arguments> basicWithinRangeProvider() {
        return Stream.of(Arguments.of("Value 5 lies strictly between the inclusive lower bound 3 and the exclusive upper bound 10", Converters.INTEGER_CONVERTER, 3, true, 10, false, "5", "5"));
    }

    private static Stream<Arguments> lowerBoundaryProvider() {
        return Stream.of(// inclusive lower bound – should succeed
        Arguments.of("Value equals the inclusive lower bound; conversion should be accepted.", Converters.INTEGER_CONVERTER, 3, true, 10, false, "3", null), // exclusive lower bound – should fail
        Arguments.of("Value equals the lower bound but the bound is exclusive; conversion must fail.", Converters.INTEGER_CONVERTER, 3, false, 10, false, "3", IllegalArgumentException.class));
    }

    private static Stream<Arguments> upperBoundaryProvider() {
        return Stream.of(// inclusive upper bound – should succeed
        Arguments.of("Value equals the inclusive upper bound; conversion should succeed.", Converters.INTEGER_CONVERTER, 3, true, 10, true, "10", null), // exclusive upper bound – should fail
        Arguments.of("Value equals the upper bound but the bound is exclusive; conversion must fail.", Converters.INTEGER_CONVERTER, 3, true, 10, false, "10", IllegalArgumentException.class));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("Value below the lower bound; conversion must be rejected.", Converters.INTEGER_CONVERTER, 3, true, 10, true, "2"), Arguments.of("Value above the upper bound; conversion must be rejected.", Converters.INTEGER_CONVERTER, 3, true, 10, true, "11"));
    }

    private static Stream<Arguments> unboundedSidesProvider() {
        return Stream.of(// No lower bound (null minimum)
        Arguments.of("No lower bound (null minimum); any negative value should be accepted as long as it is ≤ upper bound.", Converters.INTEGER_CONVERTER, null, false, 10, true, "-1000", "-1000"), // No upper bound (null maximum)
        Arguments.of("No upper bound (null maximum); any value ≥ lower bound should be accepted.", Converters.INTEGER_CONVERTER, 5, true, null, false, "1000", "1000"));
    }

    private static Stream<Arguments> exclusiveEqualBoundsProvider() {
        return Stream.of(// both exclusive – no value can satisfy
        Arguments.of("Both bounds are equal (5) but both are exclusive; no value can satisfy the range.", Converters.INTEGER_CONVERTER, 5, false, 5, false), // lower inclusive, upper exclusive – still impossible
        Arguments.of("Lower bound inclusive, upper bound exclusive with identical values (5) yields an impossible range.", Converters.INTEGER_CONVERTER, 5, true, 5, false), // lower exclusive, upper inclusive – still impossible
        Arguments.of("Lower bound exclusive, upper bound inclusive with identical values (5) also creates an impossible range.", Converters.INTEGER_CONVERTER, 5, false, 5, true));
    }

    /**
     * Verify that a value inside an inclusive range is accepted.
     */
    @Test
    void inclusiveRangeAcceptsValueWithinBounds() {
        // Delegate that converts a String to Integer
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Create a range converter for [10, 20] (both inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, true);
        // Value "15" lies inside the range and should be returned unchanged
        Integer result = rangeConverter.convert("15");
        assertEquals(15, result);
    }

    /**
     * Verify that a value equal to the lower bound is rejected when the lower bound is exclusive.
     */
    @Test
    void exclusiveLowerBoundRejectsEqualValue() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Create a range converter for (10, 20] (lower exclusive, upper inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, false, 20, true);
        // Converting "10" should fail because the lower bound is exclusive
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
    }

    /**
     * Verify that a value equal to the upper bound is rejected when the upper bound is exclusive.
     */
    @Test
    void exclusiveUpperBoundRejectsEqualValue() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Create a range converter for [10, 20) (lower inclusive, upper exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);
        // Converting "20" should fail because the upper bound is exclusive
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
    }

    /**
     * Verify that values outside the range are rejected regardless of inclusivity flags.
     */
    @Test
    void outOfRangeValuesAreRejected() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Inclusive range [10, 20]
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, true);
        // Below minimum
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("5"));
        // Above maximum
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("25"));
    }

    /**
     * Verify that the delegate converter is still used for the actual conversion.
     * Here we use a String delegate that simply returns the original string.
     */
    @Test
    void delegateIsUsedForConversion() {
        // Simple delegate that returns the raw string (identity conversion)
        Converter<String> identity = s -> s;
        // Range on strings using natural order comparator
        Converter<String> rangeConverter = Converters.rangeValueConverter(identity, "b", true, "d", true);
        // "c" is within the range and should be returned unchanged
        String result = rangeConverter.convert("c");
        assertEquals("c", result);
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicWithinRangeProvider")
    void rangeValueConverter_basicWithinRange(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, String expected) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        Integer result = range.convert(input);
        assertEquals(Integer.valueOf(expected), result);
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("lowerBoundaryProvider")
    void rangeValueConverter_lowerBoundaryInclusive(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Class<? extends Throwable> expectedException) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expectedException == null) {
            Integer result = range.convert(input);
            assertEquals(Integer.valueOf(input), result);
        } else {
            assertThrows(expectedException, () -> range.convert(input));
        }
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("upperBoundaryProvider")
    void rangeValueConverter_upperBoundaryInclusive(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Class<? extends Throwable> expectedException) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expectedException == null) {
            Integer result = range.convert(input);
            assertEquals(Integer.valueOf(input), result);
        } else {
            assertThrows(expectedException, () -> range.convert(input));
        }
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfRangeProvider")
    void rangeValueConverter_outOfRange(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        assertThrows(IllegalArgumentException.class, () -> range.convert(input), description);
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unboundedSidesProvider")
    void rangeValueConverter_unboundedSides(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, String expected) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        Integer result = range.convert(input);
        assertEquals(Integer.valueOf(expected), result);
    }

    // ------------------------------------------------------------------
    @Test
    void rangeValueConverter_invalidRangeDefinition() {
        // Minimum greater than maximum – factory should reject immediately
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 10, true, 5, true));
    }

    // ------------------------------------------------------------------
    @Test
    void rangeValueConverter_nullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(null, 1, true, 5, true));
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exclusiveEqualBoundsProvider")
    void rangeValueConverter_exclusiveEqualBounds(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc) {
        // All three variants should throw IllegalArgumentException at construction time
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(delegate, min, minInc, max, maxInc), description);
    }
}
