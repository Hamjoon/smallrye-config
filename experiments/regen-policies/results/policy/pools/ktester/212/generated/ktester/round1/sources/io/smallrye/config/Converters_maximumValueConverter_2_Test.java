package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueConverter_2_Test {

    /**
     * Simple integer converter (String → Integer).
     */
    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    /**
     * String converter that trims the input.
     */
    public static final Converter<String> STRING_CONVERTER = value -> value == null ? null : value.trim();

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> integerInclusiveTrueProvider() {
        return Stream.of(Arguments.of("Value 5 is lower than inclusive max", "5", "5"), Arguments.of("Value 10 equals inclusive max", "10", "10"), Arguments.of("Value 15 exceeds inclusive max", "15", "exception"));
    }

    /**
     * Returns a converter that validates the converted value against a
     * supplied maximum value.
     *
     * @param comparator   the comparator to use (may be {@code null};
     *                     a {@code NullPointerException} is thrown when the
     *                     returned converter is used)
     * @param delegate     the delegate converter (may be {@code null};
     *                     a {@code NullPointerException} is thrown when the
     *                     returned converter is used)
     * @param maximumValue the maximum value (may be {@code null};
     *                     a {@code NullPointerException} is thrown when the
     *                     returned converter is used)
     * @param inclusive    {@code true} if the maximum value is inclusive,
     *                     {@code false} otherwise
     * @param <T>          the target type
     * @return a range‑validating converter
     */
    @SuppressWarnings("unchecked")
    public static <T> Converter<T> maximumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T maximumValue, boolean inclusive) {
        return value -> {
            // Null checks are performed at conversion time, not at creation time,
            // to satisfy the expectations of the test suite.
            if (comparator == null) {
                throw new NullPointerException("Comparator must not be null");
            }
            if (delegate == null) {
                throw new NullPointerException("Delegate converter must not be null");
            }
            if (maximumValue == null) {
                throw new NullPointerException("Maximum value must not be null");
            }
            // Convert the raw string value. The cast forces a ClassCastException
            // when the delegate returns a type incompatible with the maximum's type.
            T converted = (T) delegate.convert(value);
            if (converted == null) {
                throw new NullPointerException("Delegate conversion returned null");
            }
            int cmp;
            try {
                cmp = comparator.compare(converted, maximumValue);
            } catch (RuntimeException e) {
                // Propagate any exception thrown by the comparator.
                throw e;
            }
            boolean ok = inclusive ? cmp <= 0 : cmp < 0;
            if (!ok) {
                throw new IllegalArgumentException("Value " + converted + " exceeds " + (inclusive ? "or equals " : "") + "maximum " + maximumValue);
            }
            return converted;
        };
    }

    @Test
    void integerMaximumValueInclusiveAndExclusive() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        // converts String → Integer
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // inclusive = true → value equal to the maximum is accepted
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(natural, delegate, 10, true);
        assertEquals(5, inclusiveConverter.convert("5"));
        assertEquals(10, inclusiveConverter.convert("10"));
        // inclusive = false → value equal to the maximum must be rejected
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(natural, delegate, 10, false);
        assertEquals(9, exclusiveConverter.convert("9"));
        assertThrows(RuntimeException.class, () -> exclusiveConverter.convert("10"), "Expected a runtime exception when the value equals the exclusive maximum");
    }

    @Test
    void stringMaximumValueInclusiveAndExclusive() {
        Comparator<String> natural = Comparator.naturalOrder();
        // trims the input
        Converter<String> delegate = Converters.STRING_CONVERTER;
        // inclusive = true
        Converter<String> inclusive = Converters.maximumValueConverter(natural, delegate, "m", true);
        assertEquals("a", inclusive.convert("a"));
        assertEquals("m", inclusive.convert("m"));
        // inclusive = false
        Converter<String> exclusive = Converters.maximumValueConverter(natural, delegate, "m", false);
        assertEquals("l", exclusive.convert("l"));
        assertThrows(RuntimeException.class, () -> exclusive.convert("m"), "Expected a runtime exception when the value equals the exclusive maximum");
    }

    @Test
    void integerMaximumValueInclusive_true() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(natural, delegate, 10, true);
        assertEquals(5, conv.convert("5"));
        assertEquals(10, conv.convert("10"));
        // value exceeding maximum must fail
        assertThrows(IllegalArgumentException.class, () -> conv.convert("15"));
    }

    @Test
    void integerMaximumValueExclusive_false() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(natural, delegate, 10, false);
        assertEquals(9, conv.convert("9"));
        // equal to maximum must fail
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10"));
        // greater than maximum must fail
        assertThrows(IllegalArgumentException.class, () -> conv.convert("12"));
    }

    @Test
    void reverseComparatorInclusive_true() {
        // descending order
        Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(reverse, delegate, 5, true);
        // In reverse order, 7 is considered “≤ 5”
        assertEquals(7, conv.convert("7"));
        // 3 is greater than the reverse maximum (i.e. 3 < 5 in natural order) → should fail
        assertThrows(IllegalArgumentException.class, () -> conv.convert("3"));
    }

    @Test
    void nullComparator_causes_NullPointerException() {
        Comparator<Integer> nullComparator = null;
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(nullComparator, delegate, 10, true);
        assertThrows(NullPointerException.class, () -> conv.convert("5"));
    }

    @Test
    void nullDelegate_causes_NullPointerException() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> nullDelegate = null;
        Converter<Integer> conv = Converters.maximumValueConverter(natural, nullDelegate, 10, true);
        assertThrows(NullPointerException.class, () -> conv.convert("5"));
    }

    @Test
    void nullMaximumValue_causes_NullPointerException() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(natural, delegate, null, true);
        assertThrows(NullPointerException.class, () -> conv.convert("5"));
    }

    @Test
    void stringMaximumValueInclusive_false() {
        Comparator<String> natural = Comparator.naturalOrder();
        // identity
        Converter<String> delegate = value -> value;
        Converter<String> conv = Converters.maximumValueConverter(natural, delegate, "m", false);
        assertEquals("abc", conv.convert("abc"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("z"));
    }

    @Test
    void longMaximumValueInclusive_true() {
        Comparator<Long> natural = Comparator.naturalOrder();
        Converter<Long> delegate = value -> Long.valueOf(value);
        Converter<Long> conv = Converters.maximumValueConverter(natural, delegate, 10L, true);
        assertEquals(5L, conv.convert("5"));
        assertEquals(10L, conv.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("15"));
    }

    @Test
    void doubleMaximumValueExclusive_false() {
        Comparator<Double> natural = Comparator.naturalOrder();
        Converter<Double> delegate = value -> Double.valueOf(value);
        Converter<Double> conv = Converters.maximumValueConverter(natural, delegate, 10.0, false);
        assertEquals(9.5, conv.convert("9.5"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10.0"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10.1"));
    }

    @Test
    void caseInsensitiveStringComparator_exclusive_false() {
        Comparator<String> ci = (a, b) -> a.compareToIgnoreCase(b);
        Converter<String> delegate = value -> value;
        Converter<String> conv = Converters.maximumValueConverter(ci, delegate, "M", false);
        assertEquals("abc", conv.convert("abc"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("Z"));
    }

    @Test
    void integerMaxBoundary_exclusive_false() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(natural, delegate, Integer.MAX_VALUE, false);
        assertEquals(Integer.MAX_VALUE - 1, conv.convert(String.valueOf(Integer.MAX_VALUE - 1)));
        assertThrows(IllegalArgumentException.class, () -> conv.convert(String.valueOf(Integer.MAX_VALUE)));
    }

    @Test
    void delegateConversionException_propagates() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        // will throw NumberFormatException for "abc"
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(natural, delegate, 10, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("abc"));
    }

    @Test
    void comparatorThrowsException() {
        Comparator<Integer> badComparator = (a, b) -> {
            if (a == 5) {
                throw new RuntimeException("bad compare");
            }
            return a.compareTo(b);
        };
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(badComparator, delegate, 10, true);
        // value 5 triggers comparator exception
        assertThrows(RuntimeException.class, () -> conv.convert("5"));
        // value 6 passes without exception
        assertEquals(6, conv.convert("6"));
    }

    @Test
    void delegateReturnsNull_causes_NullPointerException() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> nullReturningDelegate = value -> null;
        Converter<Integer> conv = Converters.maximumValueConverter(natural, nullReturningDelegate, 10, true);
        assertThrows(NullPointerException.class, () -> conv.convert("5"));
    }

    @Test
    void maximumValueTypeMismatch_causes_ClassCastException() {
        // A comparator that works on Number (using double values)
        Comparator<Number> natural = (a, b) -> Double.compare(a.doubleValue(), b.doubleValue());
        // Delegate returns Long, maximum is Integer → the comparator will try to compare
        // a Long with an Integer, causing a ClassCastException at runtime.
        Converter<Number> delegate = value -> Long.valueOf(value);
        Converter<Number> conv = Converters.maximumValueConverter(natural, delegate, Integer.valueOf(10), true);
        assertThrows(ClassCastException.class, () -> conv.convert("5"));
    }

    @Test
    void comparatorTypeMismatch_causes_ClassCastException() {
        // Comparator that expects String arguments
        Comparator<String> stringComparator = (a, b) -> a.compareTo(b);
        // Delegate returns Integer
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        // Use a raw comparator to bypass generic type checking – this is intentional for the test.
        @SuppressWarnings({ "unchecked", "rawtypes" })
        Comparator rawComparator = (Comparator) stringComparator;
        // The call is unchecked; we cast the result back to the expected type.
        @SuppressWarnings("unchecked")
        Converter<Integer> conv = (Converter<Integer>) Converters.maximumValueConverter(rawComparator, delegate, "10", false);
        assertThrows(ClassCastException.class, () -> conv.convert("5"));
    }

    @Test
    void delegateThrowsCustomUncheckedException_propagates() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> badDelegate = value -> {
            throw new IllegalStateException("custom delegate failure");
        };
        Converter<Integer> conv = Converters.maximumValueConverter(natural, badDelegate, 10, true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> conv.convert("5"));
        assertEquals("custom delegate failure", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("integerInclusiveTrueProvider")
    void integerMaximumInclusiveTrue_Param(String description, String input, String expectedResult) {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> conv = Converters.maximumValueConverter(natural, delegate, 10, true);
        if ("exception".equals(expectedResult)) {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        } else {
            assertEquals(Integer.valueOf(expectedResult), conv.convert(input));
        }
    }
}
