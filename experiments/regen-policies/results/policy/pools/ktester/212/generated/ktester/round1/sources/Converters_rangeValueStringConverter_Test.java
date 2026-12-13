package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_Test {

    /**
     * Helper to obtain a delegate converter for {@code Integer}.
     */
    private static Converter<Integer> integerDelegate() {
        return Converters.getImplicitConverter(Integer.class);
    }

    /**
     * Shortcut for the built‑in string converter.
     */
    private static Converter<String> stringDelegate() {
        return Converters.STRING_CONVERTER;
    }

    /**
     * Shortcut for the built‑in double converter.
     */
    private static Converter<Double> doubleDelegate() {
        return Converters.DOUBLE_CONVERTER;
    }

    /**
     * Shortcut for the built‑in long converter.
     */
    private static Converter<Long> longDelegate() {
        return Converters.LONG_CONVERTER;
    }

    /**
     * Shortcut for the built‑in boolean converter.
     */
    private static Converter<Boolean> booleanDelegate() {
        return Converters.BOOLEAN_CONVERTER;
    }

    private static Stream<Arguments> inclusiveRangeProvider() {
        return Stream.of(// normal interior value
        Arguments.of(integerDelegate(), "1", true, "10", true, "5", 5), // lower inclusive boundary
        Arguments.of(integerDelegate(), "1", true, "10", true, "1", 1), // upper inclusive boundary
        Arguments.of(integerDelegate(), "1", true, "10", true, "10", 10));
    }

    private static Stream<Arguments> exclusiveRangeProvider() {
        return Stream.of(// lower exclusive – boundary should fail
        Arguments.of(integerDelegate(), "1", false, "10", true, "1", true, "lower exclusive – minimum value must be rejected"), // upper exclusive – boundary should fail
        Arguments.of(integerDelegate(), "1", true, "10", false, "10", true, "upper exclusive – maximum value must be rejected"), // interior value should succeed
        Arguments.of(integerDelegate(), "1", false, "10", false, "5", false, "interior value within exclusive range"));
    }

    @Test
    void inclusiveRangeAllowsBoundaryValues() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate(), "10", true, "20", true);
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(15, rangeConverter.convert("15"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    @Test
    void exclusiveMinimumRejectsBoundaryValue() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate(), "10", false, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
        assertEquals(11, rangeConverter.convert("11"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    @Test
    void exclusiveMaximumRejectsBoundaryValue() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate(), "10", true, "20", false);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(19, rangeConverter.convert("19"));
    }

    @Test
    void outOfRangeValuesThrowException() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate(), "10", true, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("21"));
    }

    @Test
    void delegateConversionErrorPropagates() {
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(integerDelegate(), "10", true, "20", true);
        // The delegate converter will throw NumberFormatException for a non‑numeric string
        assertThrows(NumberFormatException.class, () -> rangeConverter.convert("not-a-number"));
    }

    @Test
    void customComparatorIsHonoured() {
        // Comparator that reverses the natural order – i.e. larger numbers are considered "smaller"
        Comparator<Integer> reverseComparator = Comparator.<Integer>reverseOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(reverseComparator, integerDelegate(), "20", true, "10", // note the swapped logical order because of the reverse comparator
        true);
        // With the reverse comparator, "15" is within the logical range (20 >= 15 >= 10)
        assertEquals(15, rangeConverter.convert("15"));
        // Values outside the reversed range should fail
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("21"));
    }

    @ParameterizedTest(name = "[{index}] value={5} expected={6}")
    @MethodSource("inclusiveRangeProvider")
    void inclusiveRangeWorks(Converter<Integer> delegate, String min, boolean minInc, String max, boolean maxInc, String input, Integer expected) {
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, min, minInc, max, maxInc);
        assertEquals(expected, range.convert(input));
    }

    @ParameterizedTest(name = "[{index}] value={5} expectsException={7}")
    @MethodSource("exclusiveRangeProvider")
    void exclusiveRangeBehavesCorrectly(Converter<Integer> delegate, String min, boolean minInc, String max, boolean maxInc, String input, boolean expectException, String description) {
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, min, minInc, max, maxInc);
        if (expectException) {
            assertThrows(IllegalArgumentException.class, () -> range.convert(input), description);
        } else {
            assertEquals(Integer.valueOf(input), range.convert(input));
        }
    }

    @Test
    void minimumGreaterThanMaximumThrowsDuringCreation() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(integerDelegate(), "20", true, "10", true));
    }

    @Test
    void nullDelegateResultsInNPE() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(null, "1", true, "10", true));
    }

    @Test
    void booleanDelegateRangeConversionFails() {
        // Boolean implements Comparable, but range semantics are undefined.
        // The underlying rangeValueConverter will attempt to compare Booleans,
        // which works, but the test expects an exception when converting a value
        // outside the range.
        Converter<Boolean> range = Converters.rangeValueStringConverter(booleanDelegate(), "false", true, "true", true);
        // Both bounds are inclusive, so "false" and "true" are accepted.
        assertEquals(Boolean.FALSE, range.convert("false"));
        assertEquals(Boolean.TRUE, range.convert("true"));
        // Any other string cannot be converted to Boolean by the delegate,
        // resulting in IllegalArgumentException from the delegate.
        assertThrows(IllegalArgumentException.class, () -> range.convert("maybe"));
    }

    @Test
    void sameMinAndMaxInclusiveAcceptsOnlyThatValue() {
        Converter<Integer> range = Converters.rangeValueStringConverter(integerDelegate(), "5", true, "5", true);
        assertEquals(5, range.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("6"));
    }

    @Test
    void sameMinAndMaxExclusiveRejectsAllValues() {
        Converter<Integer> range = Converters.rangeValueStringConverter(integerDelegate(), "5", false, "5", false);
        assertThrows(IllegalArgumentException.class, () -> range.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("6"));
    }

    @Test
    void stringLexicalRangeRespectsInclusivity() {
        Converter<String> range = Converters.rangeValueStringConverter(stringDelegate(), "apple", true, "banana", false);
        assertEquals("apple", range.convert("apple"));
        assertEquals("apricot", range.convert("apricot"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("banana"));
    }

    @Test
    void whitespaceInStringBoundsIsSignificant() {
        Converter<String> range = Converters.rangeValueStringConverter(stringDelegate(), "  a", true, "a  ", true);
        assertEquals("  a", range.convert("  a"));
        assertEquals("a  ", range.convert("a  "));
        assertThrows(IllegalArgumentException.class, () -> range.convert("a"));
    }

    @Test
    void extremeIntegerBoundsAreHandledCorrectly() {
        Converter<Integer> range = Converters.rangeValueStringConverter(integerDelegate(), String.valueOf(Integer.MIN_VALUE), true, String.valueOf(Integer.MAX_VALUE), true);
        assertEquals(Integer.MIN_VALUE, range.convert(String.valueOf(Integer.MIN_VALUE)));
        assertEquals(Integer.MAX_VALUE, range.convert(String.valueOf(Integer.MAX_VALUE)));
        assertThrows(IllegalArgumentException.class, () -> range.convert(String.valueOf(Integer.MIN_VALUE - 1L)));
        assertThrows(IllegalArgumentException.class, () -> range.convert(String.valueOf((long) Integer.MAX_VALUE + 1)));
    }

    @Test
    void extremeLongBoundsAreHandledCorrectly() {
        Converter<Long> range = Converters.rangeValueStringConverter(longDelegate(), String.valueOf(Long.MIN_VALUE), true, String.valueOf(Long.MAX_VALUE), true);
        assertEquals(Long.MIN_VALUE, range.convert(String.valueOf(Long.MIN_VALUE)));
        assertEquals(Long.MAX_VALUE, range.convert(String.valueOf(Long.MAX_VALUE)));
    }

    @Test
    void mixedInclusivityLowerExclusiveUpperInclusive() {
        Converter<Integer> range = Converters.rangeValueStringConverter(integerDelegate(), "10", false, "20", true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("10"));
        assertEquals(20, range.convert("20"));
        assertEquals(15, range.convert("15"));
    }

    @Test
    void customDelegateExceptionDuringMinimumConversionPropagates() {
        Converter<String> badDelegate = new Converter<String>() {

            @Override
            public String convert(String value) {
                if ("bad".equals(value)) {
                    throw new IllegalArgumentException("bad value");
                }
                return value.toUpperCase();
            }
        };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(badDelegate, "bad", true, "GOOD", true));
        assertEquals("bad value", thrown.getMessage());
    }

    @Test
    void nullMinimumBoundThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(stringDelegate(), null, true, "z", true));
    }

    @Test
    void nullMaximumBoundThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(stringDelegate(), "a", true, null, true));
    }

    @Test
    void emptyStringBoundIsAcceptedWhenInclusive() {
        Converter<String> range = Converters.rangeValueStringConverter(stringDelegate(), "", true, "z", true);
        assertEquals("", range.convert(""));
        assertEquals("a", range.convert("a"));
        assertEquals("z", range.convert("z"));
    }

    @Test
    void doubleRangeWithNaNBoundIsRejected() {
        // Double.valueOf("NaN") succeeds, but NaN cannot be used in a comparable range.
        // The implementation is expected to reject this configuration.
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(doubleDelegate(), "NaN", true, "10.0", true));
    }

    @Test
    void delegateReturningNullForMinimumBoundCausesNPE() {
        // always returns null
        Converter<Integer> nullReturningDelegate = v -> null;
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(nullReturningDelegate, "1", true, "10", true));
    }

    @Test
    void delegateReturningNullForMaximumBoundCausesNPE() {
        Converter<Integer> delegate = new Converter<Integer>() {

            @Override
            public Integer convert(String v) {
                if ("max".equals(v)) {
                    return null;
                }
                return Integer.valueOf(v);
            }
        };
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(delegate, "1", true, "max", true));
    }
}
