package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueConverter_2_Test {

    private static Stream<Arguments> inclusiveLowerExclusiveUpperProvider() {
        return Stream.of(Arguments.of(15, "15", 15, "Value 15 is between 10 (inclusive) and 20 (exclusive)"), Arguments.of(20, "20", IllegalArgumentException.class, "Value 20 equals the upper bound but maxInclusive is false"), Arguments.of(10, "10", 10, "Value 10 equals the lower bound and minInclusive is true"), Arguments.of(9, "9", IllegalArgumentException.class, "Value 9 is below the lower bound"));
    }

    private static Stream<Arguments> exclusiveLowerInclusiveUpperProvider() {
        return Stream.of(Arguments.of(15, "15", 15, "Value 15 equals the upper bound and maxInclusive is true"), Arguments.of(5, "5", IllegalArgumentException.class, "Value 5 equals the lower bound but minInclusive is false"), Arguments.of(10, "10", 10, "Value 10 lies strictly inside the range"), Arguments.of(16, "16", IllegalArgumentException.class, "Value 16 exceeds the upper bound"));
    }

    /**
     * Verify that a value inside the inclusive range is accepted and returned unchanged.
     */
    @Test
    void inclusiveRangeAcceptsBoundaryAndInsideValues() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // converts from String to Integer
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: [10, 20] inclusive
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, // minimumValue
        10, // minInclusive
        true, // maximumValue
        20, // maxInclusive
        true);
        // inside the range
        assertEquals(15, rangeConverter.convert("15"));
        // lower boundary (inclusive)
        assertEquals(10, rangeConverter.convert("10"));
        // upper boundary (inclusive)
        assertEquals(20, rangeConverter.convert("20"));
    }

    /**
     * Verify that values outside an inclusive range cause an exception.
     */
    @Test
    void inclusiveRangeRejectsOutsideValues() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: [10, 20] inclusive
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, true);
        // below minimum
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
        // above maximum
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("21"));
    }

    /**
     * Verify exclusive boundaries: values equal to the limits are rejected,
     * while values strictly inside are accepted.
     */
    @Test
    void exclusiveRangeBehaviour() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: (10, 20) exclusive
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, false, 20, false);
        // inside the range
        assertEquals(15, rangeConverter.convert("15"));
        // boundaries (exclusive) must fail
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
    }

    /**
     * Verify that a missing lower bound (null minimum) works as an unbounded minimum.
     */
    @Test
    void unboundedMinimum() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: (null, 5]  → only an upper bound
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, // no minimum
        null, true, 5, true);
        // any value ≤ 5 should be accepted
        assertEquals(5, rangeConverter.convert("5"));
        assertEquals(0, rangeConverter.convert("0"));
        assertEquals(-100, rangeConverter.convert("-100"));
        // greater than 5 must be rejected
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("6"));
    }

    /**
     * Verify that a missing upper bound (null maximum) works as an unbounded maximum.
     */
    @Test
    void unboundedMaximum() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: [5, null) → only a lower bound
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 5, true, // no maximum
        null, true);
        // any value ≥ 5 should be accepted
        assertEquals(5, rangeConverter.convert("5"));
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(1000, rangeConverter.convert("1000"));
        // less than 5 must be rejected
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
    }

    /**
     * Verify that passing a {@code null} value to the returned converter
     * results in a {@link NullPointerException} (consistent with the delegate converters).
     */
    @Test
    void nullInputThrowsNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 0, true, 10, true);
        assertThrows(NullPointerException.class, () -> rangeConverter.convert(null));
    }

    /**
     * Inclusive lower bound / exclusive upper bound scenarios.
     */
    @ParameterizedTest(name = "{index}: value={0} → {2}")
    @MethodSource("inclusiveLowerExclusiveUpperProvider")
    void inclusiveLowerExclusiveUpper(Integer testValue, String inputString, Object expected, String description) {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: [10, 20)  (inclusive lower, exclusive upper)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, false);
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> rangeConverter.convert(inputString), description);
        } else {
            assertEquals(expected, rangeConverter.convert(inputString), description);
        }
    }

    /**
     * Exclusive lower bound / inclusive upper bound scenarios.
     */
    @ParameterizedTest(name = "{index}: value={0} → {2}")
    @MethodSource("exclusiveLowerInclusiveUpperProvider")
    void exclusiveLowerInclusiveUpper(Integer testValue, String inputString, Object expected, String description) {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // range: (5, 15]  (exclusive lower, inclusive upper)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 5, false, 15, true);
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> rangeConverter.convert(inputString), description);
        } else {
            assertEquals(expected, rangeConverter.convert(inputString), description);
        }
    }

    @Test
    void nullComparatorShouldThrowNPE() {
        Comparator<Integer> nullComparator = null;
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(nullComparator, delegate, 0, true, 10, true), "Factory must reject a null comparator");
    }

    @Test
    void nullDelegateShouldThrowNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> nullDelegate = null;
        assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(comparator, nullDelegate, 0, true, 10, true), "Factory must reject a null delegate converter");
    }

    @Test
    void minimumGreaterThanMaximumShouldThrowIAE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(comparator, delegate, 20, true, 10, true), "minimumValue (20) > maximumValue (10) must be rejected");
    }

    @Test
    void equalBoundsBothExclusiveShouldThrowIAE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(comparator, delegate, 5, false, 5, false), "Equal bounds with both exclusive leaves no valid value");
    }

    @Test
    void delegateConversionFailureIsPropagated(@Mock Converter<Integer> throwingDelegate) {
        // Configure the mock to throw NumberFormatException when converting "abc"
        org.mockito.Mockito.when(throwingDelegate.convert("abc")).thenThrow(new NumberFormatException("Invalid number"));
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // Range that would otherwise accept the value
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, throwingDelegate, 0, true, 100, true);
        // The NumberFormatException must bubble up unchanged
        assertThrows(NumberFormatException.class, () -> rangeConverter.convert("abc"));
    }
}
