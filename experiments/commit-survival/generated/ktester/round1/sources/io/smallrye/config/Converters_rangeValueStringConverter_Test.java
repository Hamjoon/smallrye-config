package io.smallrye.config;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_Test {

    private Converter<Integer> integerDelegate;

    public static final Converter<Integer> INTEGER_CONVERTER = s -> {
        try {
            return Integer.valueOf(s);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    };

    public static final Converter<Long> LONG_CONVERTER = s -> {
        try {
            return Long.valueOf(s);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    };

    public static final Converter<Double> DOUBLE_CONVERTER = s -> {
        try {
            return Double.valueOf(s);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    };

    public static final Converter<Boolean> BOOLEAN_CONVERTER = s -> {
        if ("true".equalsIgnoreCase(s)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(s)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid boolean: " + s);
    };

//     public static final Converter<String> STRING_CONVERTER = Function.identity()::apply;

    @BeforeEach
    void setupBeforeEach() {
        // Use the built‑in integer converter as the delegate for all tests
        integerDelegate = Converters.INTEGER_CONVERTER;
    }

    /* ----------------------------------------------------------------------
     *  Parameter provider for inclusive integer bounds tests
     * ---------------------------------------------------------------------- */
    private static Stream<Arguments> integerInclusiveBoundsProvider() {
        return Stream.of(// lower bound inclusive – success
        Arguments.of("10", 10), // upper bound inclusive – success
        Arguments.of("20", 20), // strictly inside the range – success
        Arguments.of("15", 15), // below minimum – failure
        Arguments.of("5", IllegalArgumentException.class), // above maximum – failure
        Arguments.of("25", IllegalArgumentException.class));
    }

    @Test
    void convertValueWithinInclusiveRange() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        Integer result = rangeConverter.convert("15");
        assertEquals(15, result);
    }

    @Test
    void convertValueExactlyOnInclusiveBounds() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    @Test
    void convertValueExactlyOnExclusiveLowerBoundFails() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", false, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
    }

    @Test
    void convertValueExactlyOnExclusiveUpperBoundFails() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", false);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
    }

    @Test
    void convertValueBelowMinimumFails() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("5"));
    }

    @Test
    void convertValueAboveMaximumFails() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("25"));
    }

    @Test
    void delegateConversionFailurePropagates() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("not-a-number"));
    }

    @Test
    void customComparatorIsHonoured() {
        Comparator<Integer> reverseComparator = Comparator.reverseOrder();
        // With a reverse comparator the logical minimum becomes the larger number.
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(reverseComparator, integerDelegate, // logical minimum (larger value)
        "20", // logical minimum (larger value)
        true, "10", // logical maximum (smaller value)
        true);
        // 15 is out of range when order is reversed
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("15"));
        // The logical maximum (20) should be accepted
        assertEquals(20, rangeConverter.convert("20"));
    }

    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("integerInclusiveBoundsProvider")
    void rangeValueStringConverter_IntegerInclusiveBounds(String value, Object expected) {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "10", true, "20", true);
        if (expected instanceof Integer) {
            assertEquals(expected, rangeConverter.convert(value));
        } else {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> rangeConverter.convert(value));
        }
    }

    @Test
    void rangeValueStringConverter_LongExclusiveLowerBound() {
        Converter<Long> rangeConverter = Converters.rangeValueStringConverter(LONG_CONVERTER, "1000", false, "2000", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("1000"));
        assertEquals(1500L, rangeConverter.convert("1500"));
    }

    @Test
    void rangeValueStringConverter_DoubleMinGreaterThanMax() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(DOUBLE_CONVERTER, "5.5", true, "2.2", true));
    }

    @Test
    void rangeValueStringConverter_IntegerMinEqualsMaxInclusive() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate, "42", true, "42", true);
        assertEquals(42, rangeConverter.convert("42"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("43"));
    }

    @Test
    void rangeValueStringConverter_IntegerMinEqualsMaxExclusive() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "7", false, "7", false));
    }

    @Test
    void rangeValueStringConverter_InvalidNumericStringForBounds_Minimum() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "notANumber", true, "20", true));
    }

    @Test
    void rangeValueStringConverter_InvalidNumericStringForBounds_Maximum() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "10", true, "NaN", true));
    }

    @Test
    void rangeValueStringConverter_BooleanInclusiveBounds() {
        Converter<Boolean> rangeConverter = Converters.rangeValueStringConverter(BOOLEAN_CONVERTER, "true", true, "true", true);
        assertEquals(Boolean.TRUE, rangeConverter.convert("true"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("false"));
    }

    @Test
    void rangeValueStringConverter_StringLexicographicRange() {
        Converter<String> rangeConverter = Converters.rangeValueStringConverter(STRING_CONVERTER, "apple", true, "banana", false);
        assertEquals("apple", rangeConverter.convert("apple"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("banana"));
        assertEquals("apricot", rangeConverter.convert("apricot"));
    }

    @Test
    void rangeValueStringConverter_NullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(null, "10", true, "20", true));
    }

    @Test
    void rangeValueStringConverter_NullMinimumBound() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(integerDelegate, null, true, "20", true));
    }

    @Test
    void rangeValueStringConverter_NullMaximumBound() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "10", true, null, true));
    }

    @Test
    void rangeValueStringConverter_DelegateReturnsNullBound(@Mock Converter<String> nullReturningConverter) {
        when(nullReturningConverter.convert(anyString())).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(nullReturningConverter, "any", true, "any", true));
    }

    @Test
    void rangeValueStringConverter_DelegateConversionThrowsUnexpectedException(@Mock Converter<String> exceptionThrowingConverter) {
        when(exceptionThrowingConverter.convert(anyString())).thenThrow(new IllegalStateException("unexpected"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Converters.rangeValueStringConverter(exceptionThrowingConverter, "trigger", true, "trigger", true));
        assertEquals("unexpected", ex.getMessage());
    }

    @Test
    void rangeValueStringConverter_IntegerOverflowBound() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "2147483648", true, "2147483649", true));
    }

    @Test
    void rangeValueStringConverter_SameBoundsMixedInclusivity() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate, "42", true, "42", false));
    }

    @Test
    void rangeValueStringConverter_CustomComparatorIsHonoured() {
        Comparator<Integer> reverseComparator = Comparator.reverseOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(reverseComparator, integerDelegate, // logical minimum (larger value)
        "20", // logical minimum (larger value)
        true, "10", // logical maximum (smaller value)
        true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("15"));
        assertEquals(20, rangeConverter.convert("20"));
    }
}