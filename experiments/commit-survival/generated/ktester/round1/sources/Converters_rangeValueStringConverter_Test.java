package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_Test {

    private Converter<Integer> integerDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // Use the built‑in integer converter as the delegate for all tests
        integerDelegate = Converters.INTEGER_CONVERTER;
    }

    private static Stream<Arguments> integerInclusiveBoundsProvider() {
        return Stream.of(// lower bound inclusive
        Arguments.of("10", 10), // upper bound inclusive
        Arguments.of("20", 20), // strictly inside the range
        Arguments.of("15", 15), // exclusive lower bound – should fail
        Arguments.of("10", IllegalArgumentException.class), // exclusive upper bound – should fail
        Arguments.of("20", IllegalArgumentException.class));
    }

    @Test
    void convertValueWithinInclusiveRange() {
        // given
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, // minimum value
        "10", // inclusive minimum
        true, // maximum value
        "20", // inclusive maximum
        true);
        // when
        Integer result = rangeConverter.convert("15");
        // then
        assertEquals(15, result);
    }

    @Test
    void convertValueExactlyOnInclusiveBounds() {
        // given – both bounds inclusive
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        // when / then – lower bound
        assertEquals(10, rangeConverter.convert("10"));
        // when / then – upper bound
        assertEquals(20, rangeConverter.convert("20"));
    }

    @Test
    void convertValueExactlyOnExclusiveLowerBoundFails() {
        // given – lower bound exclusive
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, // exclusive minimum
        "10", // exclusive minimum
        false, "20", true);
        // then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
    }

    @Test
    void convertValueExactlyOnExclusiveUpperBoundFails() {
        // given – upper bound exclusive
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", // exclusive maximum
        false);
        // then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
    }

    @Test
    void convertValueBelowMinimumFails() {
        // given
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        // then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("5"));
    }

    @Test
    void convertValueAboveMaximumFails() {
        // given
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        // then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("25"));
    }

    @Test
    void delegateConversionFailurePropagates() {
        // given – the delegate will throw when it cannot parse the string
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        // then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("not-a-number"));
    }

    @Test
    void customComparatorIsHonoured() {
        // given – a comparator that reverses the natural order, thus swapping min/max logic
        Comparator<Integer> reverseComparator = Comparator.reverseOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(reverseComparator, integerDelegate, // note: with reverse order, this becomes the logical *maximum*
        "20", // note: with reverse order, this becomes the logical *maximum*
        true, "10", // and this becomes the logical *minimum*
        true);
        // when – value that is between 10 and 20 (according to natural order) is now out of range
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("15"));
        // when – value equal to the logical maximum (20) should be accepted
        assertEquals(20, rangeConverter.convert("20"));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Integer delegate (inclusive bounds)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("integerInclusiveBoundsProvider")
    void rangeValueStringConverter_IntegerInclusiveBounds(String value, Object expected) {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        if (expected instanceof Integer) {
            assertEquals(expected, rangeConverter.convert(value));
        } else {
            assertThrows((Class<? extends Throwable>) expected, () -> rangeConverter.convert(value));
        }
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Long delegate (exclusive lower bound)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_LongExclusiveLowerBound() {
        // exclusive lower bound – equal to lower bound must fail
        Converter<Long> rangeConverter = Converters.rangeValueStringConverter(Converters.LONG_CONVERTER, "1000", false, "2000", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("1000"));
        assertEquals(1500L, rangeConverter.convert("1500"));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Double delegate (min > max)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_DoubleMinGreaterThanMax() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(Converters.DOUBLE_CONVERTER, "5.5", true, "2.2", true));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Integer delegate (min equals max, inclusive)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_IntegerMinEqualsMaxInclusive() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "42", true, "42", true);
        // the only allowed value
        assertEquals(42, rangeConverter.convert("42"));
        // any other value must fail
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("43"));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Integer delegate (min equals max, exclusive)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_IntegerMinEqualsMaxExclusive() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "7", false, "7", false));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Integer delegate (invalid numeric string for bounds)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_InvalidNumericStringForBounds_Minimum() {
        // minimum cannot be parsed – the delegate throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "notANumber", true, "20", true));
    }

    @Test
    void rangeValueStringConverter_InvalidNumericStringForBounds_Maximum() {
        // maximum cannot be parsed
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "10", true, "NaN", true));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Boolean delegate (both bounds inclusive)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_BooleanInclusiveBounds() {
        Converter<Boolean> rangeConverter = Converters.rangeValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", true, "true", true);
        // only "true" is accepted
        assertEquals(Boolean.TRUE, rangeConverter.convert("true"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("false"));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - String delegate (lexicographic range)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_StringLexicographicRange() {
        Converter<String> rangeConverter = Converters.rangeValueStringConverter(Converters.STRING_CONVERTER, "apple", true, "banana", // exclusive upper bound
        false);
        // lower bound inclusive
        assertEquals("apple", rangeConverter.convert("apple"));
        // upper bound exclusive – must fail
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("banana"));
        // a value between the bounds
        assertEquals("apricot", rangeConverter.convert("apricot"));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Null delegate
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_NullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(null, "10", true, "20", true));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Null bound values
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_NullMinimumBound() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(integerDelegate, null, true, "20", true));
    }

    @Test
    void rangeValueStringConverter_NullMaximumBound() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "10", true, null, true));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Delegate returns null bound
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_DelegateReturnsNullBound(@Mock Converter<String> nullReturningConverter) {
        // The mock returns null for any conversion
        when(nullReturningConverter.convert(anyString())).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(nullReturningConverter, "any", true, "any", true));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Delegate conversion throws unexpected exception
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_DelegateConversionThrowsUnexpectedException(@Mock Converter<String> exceptionThrowingConverter) {
        when(exceptionThrowingConverter.convert(anyString())).thenThrow(new IllegalStateException("unexpected"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Converters.rangeValueStringConverter(exceptionThrowingConverter, "trigger", true, "trigger", true));
        assertEquals("unexpected", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Integer overflow bound
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_IntegerOverflowBound() {
        // Values outside Integer range cause the built‑in integer converter to throw
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "2147483648", true, "2147483649", true));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Same bounds with mixed inclusivity (empty range)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_SameBoundsMixedInclusivity() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "42", true, "42", false));
    }

    /* --------------------------------------------------------------
     *  Group: rangeValueStringConverter - Custom comparator (already covered in original tests)
     * -------------------------------------------------------------- */
    @Test
    void rangeValueStringConverter_CustomComparatorIsHonoured() {
        Comparator<Integer> reverseComparator = Comparator.reverseOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(reverseComparator, integerDelegate, // logical maximum in reverse order
        "20", // logical maximum in reverse order
        true, "10", // logical minimum in reverse order
        true);
        // "15" is out of range when order is reversed
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("15"));
        // Upper bound (20) should be accepted
        assertEquals(20, rangeConverter.convert("20"));
    }
}
