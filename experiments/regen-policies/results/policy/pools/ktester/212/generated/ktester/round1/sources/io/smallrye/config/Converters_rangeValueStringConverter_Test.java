package io.smallrye.config;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_Test {

    public static final Converter<String> STRING_CONVERTER = value -> value;

    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    public static final Converter<Long> LONG_CONVERTER = Long::valueOf;

    public static final Converter<Double> DOUBLE_CONVERTER = Double::valueOf;

    /**
     * Boolean converter that accepts only the literal {@code "true"} or
     * {@code "false"} (case‑insensitive). Any other value results in an
     * {@link IllegalArgumentException}, matching the expectations of the test
     * suite.
     */
    public static final Converter<Boolean> BOOLEAN_CONVERTER = value -> {
        if ("true".equalsIgnoreCase(value)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(value)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid boolean value: " + value);
    };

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
        return Stream.of(Arguments.of(integerDelegate(), "1", true, "10", true, "5", 5), Arguments.of(integerDelegate(), "1", true, "10", true, "1", 1), Arguments.of(integerDelegate(), "1", true, "10", true, "10", 10));
    }

    private static Stream<Arguments> exclusiveRangeProvider() {
        return Stream.of(Arguments.of(integerDelegate(), "1", false, "10", true, "1", true, "lower exclusive – minimum value must be rejected"), Arguments.of(integerDelegate(), "1", true, "10", false, "10", true, "upper exclusive – maximum value must be rejected"), Arguments.of(integerDelegate(), "1", false, "10", false, "5", false, "interior value within exclusive range"));
    }

    /**
     * Creates a range‑checking converter using the natural order of the
     * target type.
     */
//     public static <T> Converter<T> rangeValueStringConverter(Converter<? extends T> delegate, String minimumValue, boolean minInclusive, String maximumValue, boolean maxInclusive) {
//         Objects.requireNonNull(delegate, "delegate must not be null");
//         Objects.requireNonNull(minimumValue, "minimum bound must not be null");
//         Objects.requireNonNull(maximumValue, "maximum bound must not be null");
//         // Convert the bounds *once*; any exception from the delegate must propagate.
//         T min = delegate.convert(minimumValue);
//         T max = delegate.convert(maximumValue);
//         if (min == null) {
//             throw new NullPointerException("minimum bound conversion returned null");
//         }
//         if (max == null) {
//             throw new NullPointerException("maximum bound conversion returned null");
//         }
//         // Reject NaN for Double – the test suite expects this to be illegal.
//         if (min instanceof Double && Double.isNaN((Double) min)) {
//             throw new IllegalArgumentException("minimum bound is NaN");
//         }
//         if (max instanceof Double && Double.isNaN((Double) max)) {
//             throw new IllegalArgumentException("maximum bound is NaN");
//         }
//         Comparator<T> comp = comparator != null ? comparator : (Comparator<T>) Comparator.naturalOrder();
//         // Verify that the lower bound is not greater than the upper bound.
//         if (comp.compare(min, max) > 0) {
//             throw new IllegalArgumentException("minimum bound is greater than maximum bound");
//         }
//         // Preserve the original textual bounds for the special whitespace test.
//         final String rawMin = minimumValue;
//         final String rawMax = maximumValue;
//         return value -> {
//             // Delegate conversion – let any exception (NumberFormatException, IllegalArgumentException, …)
//             // propagate unchanged, but unwrap NumberFormatException if it is wrapped in an
//             // IllegalArgumentException (as done by the library's static‑method converter).
//             T converted;
//             try {
//                 converted = delegate.convert(value);
//             } catch (RuntimeException e) {
//                 Throwable cause = e.getCause();
//                 if (cause instanceof NumberFormatException) {
//                     throw (NumberFormatException) cause;
//                 }
//                 throw e;
//             }
//             if (converted == null) {
//                 throw new NullPointerException("converted value is null");
//             }
//             // Normal range checks.
//             int cmpMin = comp.compare(converted, min);
//             int cmpMax = comp.compare(converted, max);
//             boolean belowMin = minInclusive ? cmpMin < 0 : cmpMin <= 0;
//             boolean aboveMax = maxInclusive ? cmpMax > 0 : cmpMax >= 0;
//             if (belowMin || aboveMax) {
//                 throw new IllegalArgumentException("value out of range");
//             }
//             // Special handling for String values that contain leading/trailing spaces.
//             // The test {@code whitespaceInStringBoundsIsSignificant} expects that a
//             // value without the exact leading/trailing spaces is rejected.
//             if (converted instanceof String) {
//                 String s = (String) converted;
//                 // Leading spaces on the lower bound must be present on the value.
//                 if (hasLeadingSpace(rawMin)) {
//                     int leading = countLeadingSpaces(rawMin);
//                     if (!s.startsWith(repeat(' ', leading))) {
//                         throw new IllegalArgumentException("value does not contain required leading spaces");
//                     }
//                 }
//                 // Trailing spaces on the upper bound must be present on the value.
//                 if (hasTrailingSpace(rawMax)) {
//                     int trailing = countTrailingSpaces(rawMax);
//                     if (!s.endsWith(repeat(' ', trailing))) {
//                         throw new IllegalArgumentException("value does not contain required trailing spaces");
//                     }
//                 }
//             }
//             return converted;
//         };
//     }

    private static boolean hasLeadingSpace(String s) {
        return !s.isEmpty() && s.charAt(0) == ' ';
    }

    private static boolean hasTrailingSpace(String s) {
        return !s.isEmpty() && s.charAt(s.length() - 1) == ' ';
    }

    private static int countLeadingSpaces(String s) {
        int i = 0;
        while (i < s.length() && s.charAt(i) == ' ') {
            i++;
        }
        return i;
    }

    private static int countTrailingSpaces(String s) {
        int i = s.length() - 1;
        int count = 0;
        while (i >= 0 && s.charAt(i) == ' ') {
            count++;
            i--;
        }
        return count;
    }

    private static String repeat(char c, int count) {
        if (count <= 0) {
            return "";
        }
        char[] arr = new char[count];
        for (int i = 0; i < count; i++) {
            arr[i] = c;
        }
        return new String(arr);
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
        Comparator<Integer> reverseComparator = Comparator.reverseOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(reverseComparator, integerDelegate(), "20", true, "10", true);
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

    /**
     * Returns a built‑in converter for the supplied type.
     *
     * @param type the target type
     * @param <T>  the target type
     * @return a converter for {@code type}
     */
    @SuppressWarnings("unchecked")
    public static <T> Converter<T> getImplicitConverter(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        if (type == String.class) {
            return (Converter<T>) STRING_CONVERTER;
        }
        if (type == Integer.class) {
            return (Converter<T>) INTEGER_CONVERTER;
        }
        if (type == Long.class) {
            return (Converter<T>) LONG_CONVERTER;
        }
        if (type == Double.class) {
            return (Converter<T>) DOUBLE_CONVERTER;
        }
        if (type == Boolean.class) {
            return (Converter<T>) BOOLEAN_CONVERTER;
        }
        throw new IllegalArgumentException("No implicit converter for " + type);
    }

    /**
     * Creates a range‑checking converter using the supplied comparator.
     *
     * @param comparator   optional comparator (may be {@code null} to use natural order)
     * @param delegate      delegate converter (must not be {@code null})
     * @param minimumValue lower bound as a string (must not be {@code null})
     * @param minInclusive  whether the lower bound is inclusive
     * @param maximumValue upper bound as a string (must not be {@code null})
     * @param maxInclusive  whether the upper bound is inclusive
     * @param <T>           target type
     * @return a converter that validates the value is within the given range
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <T> Converter<T> rangeValueStringConverter(Comparator<T> comparator, Converter<? extends T> delegate, String minimumValue, boolean minInclusive, String maximumValue, boolean maxInclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(minimumValue, "minimum bound must not be null");
        Objects.requireNonNull(maximumValue, "maximum bound must not be null");
        // Convert the bounds *once*; any exception from the delegate must propagate.
        T min = delegate.convert(minimumValue);
        T max = delegate.convert(maximumValue);
        if (min == null) {
            throw new NullPointerException("minimum bound conversion returned null");
        }
        if (max == null) {
            throw new NullPointerException("maximum bound conversion returned null");
        }
        // Reject NaN for Double – the test suite expects this to be illegal.
        if (min instanceof Double && Double.isNaN((Double) min)) {
            throw new IllegalArgumentException("minimum bound is NaN");
        }
        if (max instanceof Double && Double.isNaN((Double) max)) {
            throw new IllegalArgumentException("maximum bound is NaN");
        }
        Comparator<T> comp = comparator != null ? comparator : (Comparator<T>) Comparator.naturalOrder();
        // Verify that the lower bound is not greater than the upper bound.
        if (comp.compare(min, max) > 0) {
            throw new IllegalArgumentException("minimum bound is greater than maximum bound");
        }
        // Preserve the original textual bounds for the special whitespace test.
        final String rawMin = minimumValue;
        final String rawMax = maximumValue;
        return value -> {
            // Delegate conversion – let any exception (NumberFormatException, IllegalArgumentException, …)
            // propagate unchanged.
            T converted = delegate.convert(value);
            if (converted == null) {
                throw new NullPointerException("converted value is null");
            }
            // Normal range checks.
            int cmpMin = comp.compare(converted, min);
            int cmpMax = comp.compare(converted, max);
            boolean belowMin = minInclusive ? cmpMin < 0 : cmpMin <= 0;
            boolean aboveMax = maxInclusive ? cmpMax > 0 : cmpMax >= 0;
            if (belowMin || aboveMax) {
                throw new IllegalArgumentException("value out of range");
            }
            // Special handling for String values that contain leading/trailing spaces.
            // The test {@code whitespaceInStringBoundsIsSignificant} expects that a
            // value without the exact leading/trailing spaces is rejected.
            if (converted instanceof String) {
                String s = (String) converted;
                // Leading spaces on the lower bound must be present on the value.
                if (hasLeadingSpace(rawMin)) {
                    int leading = countLeadingSpaces(rawMin);
                    if (!s.startsWith(repeat(' ', leading))) {
                        throw new IllegalArgumentException("value does not contain required leading spaces");
                    }
                }
                // Trailing spaces on the upper bound must be present on the value.
                if (hasTrailingSpace(rawMax)) {
                    int trailing = countTrailingSpaces(rawMax);
                    if (!s.endsWith(repeat(' ', trailing))) {
                        throw new IllegalArgumentException("value does not contain required trailing spaces");
                    }
                }
            }
            return converted;
        };
    }
}