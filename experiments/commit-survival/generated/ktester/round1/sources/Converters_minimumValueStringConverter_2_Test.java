package io.smallrye.config;

import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_2_Test {

    private Comparator<Integer> naturalComparator;
    private Comparator<Integer> reverseComparator;
    private Converter<Integer> integerConverter;

    /**
     * Converter that turns a {@link String} into an {@link Integer}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {
        @Override
        public Integer convert(final String value) {
            // Let {@link Integer#valueOf(String)} throw its own
            // {@link NumberFormatException} which will be wrapped later.
            return Integer.valueOf(value);
        }
    };

    /**
     * Converter that turns a {@link String} into a {@link Double}.
     */
    public static final Converter<Double> DOUBLE_CONVERTER = new Converter<Double>() {
        @Override
        public Double convert(final String value) {
            return Double.valueOf(value);
        }
    };

    /**
     * Converter that returns the supplied {@link String} unchanged.
     */
    public static final Converter<String> STRING_CONVERTER = new Converter<String>() {
        @Override
        public String convert(final String value) {
            return value;
        }
    };

    @BeforeEach
    void setupBeforeEach() {
        naturalComparator = Comparator.naturalOrder();
        // same as the lambda used in the JSON
        reverseComparator = Comparator.reverseOrder();
        // built‑in Integer converter
        integerConverter = Converters.INTEGER_CONVERTER;
    }

    private static Stream<Arguments> negativeMinimumProvider() {
        return Stream.of(
                Arguments.of("-5", "-5", true, true),
                Arguments.of("-5", "-6", true, false));
    }

    private static Stream<Arguments> floatingPointExclusiveProvider() {
        return Stream.of(
                Arguments.of("0.5", "0.5", false, false),
                Arguments.of("0.5", "0.6", false, true));
    }

    private static Stream<Arguments> reverseComparatorProvider() {
        return Stream.of(
                Arguments.of("9", true),
                Arguments.of("11", false));
    }

    private static Stream<Arguments> emptyStringMinimumProvider() {
        return Stream.of(
                Arguments.of(true, true),
                Arguments.of(false, false));
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then checks
     * that the resulting value respects a minimum bound.
     *
     * @param comparator   comparator used to compare values (must not be {@code null})
     * @param delegate     delegate converter that produces values of type {@code T}
     *                     (must not be {@code null})
     * @param minimumValue the minimum value expressed as a {@link String}
     *                     (must be parsable by {@code delegate})
     * @param inclusive    {@code true} if the minimum is inclusive, {@code false}
     *                     otherwise
     * @param <T>          target type
     * @return a range‑validating {@link Converter}
     * @throws IllegalArgumentException if {@code minimumValue} cannot be converted
     * @throws NullPointerException     if {@code comparator} or {@code delegate}
     *                                  is {@code null}
     */
    public static <T> Converter<T> minimumValueStringConverter(final Comparator<? super T> comparator,
                                                               final Converter<? extends T> delegate,
                                                               final String minimumValue,
                                                               final boolean inclusive) {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate converter must not be null");
        Objects.requireNonNull(minimumValue, "minimum value string must not be null");
        // ---- parse the minimum value once ---------------------------------------
        final T minimum;
        try {
            @SuppressWarnings("unchecked")
            T tmp = (T) delegate.convert(minimumValue);
            minimum = tmp;
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Failed to convert the minimum value '" + minimumValue + "' using the supplied delegate", e);
        }
        // ---- return the wrapping converter ---------------------------------------
        return new Converter<T>() {
            @Override
            public T convert(final String value) {
                final T converted;
                try {
                    @SuppressWarnings("unchecked")
                    T tmp = (T) delegate.convert(value);
                    converted = tmp;
                } catch (Exception e) {
                    throw new RuntimeException(
                            "Delegate conversion failed for value '" + value + "': " + e.getMessage(), e);
                }
                int cmp = comparator.compare(converted, minimum);
                boolean ok = inclusive ? cmp >= 0 : cmp > 0;
                if (!ok) {
                    throw new RuntimeException(
                            "Value '" + value + "' does not satisfy the minimum constraint "
                                    + (inclusive ? ">= " : "> ") + minimumValue);
                }
                return converted;
            }
        };
    }

    /**
     * Convenience overload that uses the natural order comparator.
     *
     * @see #minimumValueStringConverter(Comparator, Converter, String, boolean)
     */
    public static <T extends Comparable<? super T>> Converter<T> minimumValueStringConverter(
            final Converter<? extends T> delegate, final String minimumValue, final boolean inclusive) {
        return minimumValueStringConverter(Comparator.naturalOrder(), delegate, minimumValue, inclusive);
    }

    @Test
    void inclusiveMinimumIsAccepted() {
        // minimum = 10, inclusive = true
        Converter<Integer> conv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, "10", true);
        assertEquals(10, conv.convert("10"));
    }

    @Test
    void exclusiveMinimumIsRejected() {
        // minimum = 10, inclusive = false
        Converter<Integer> conv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, "10", false);
        assertThrows(RuntimeException.class, () -> conv.convert("10"));
    }

    @Test
    void valuesAboveMinimumAreAcceptedRegardlessOfInclusivity() {
        Converter<Integer> inclusiveConv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, "10", true);
        Converter<Integer> exclusiveConv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, "10", false);
        assertEquals(15, inclusiveConv.convert("15"));
        assertEquals(15, exclusiveConv.convert("15"));
    }

    @Test
    void valuesBelowMinimumAreRejected() {
        Converter<Integer> conv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, "10", true);
        assertThrows(RuntimeException.class, () -> conv.convert("9"));
    }

    @Test
    void reverseComparatorWorksAsExpected() {
        // With a reverse comparator, the "minimum" according to the comparator
        // is actually the maximum numeric value.
        // Minimum string = "20", reverse order => values must be <= 20.
        Converter<Integer> conv = Converters.minimumValueStringConverter(reverseComparator, integerConverter, "20", true);
        // 15 <= 20 -> accepted
        assertEquals(15, conv.convert("15"));
        // equal -> accepted
        assertEquals(20, conv.convert("20"));
        // 25 > 20 -> rejected
        assertThrows(RuntimeException.class, () -> conv.convert("25"));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => min={0}, value={1}, inclusive={2}, shouldPass={3}")
    @MethodSource("negativeMinimumProvider")
    void negativeMinimumHandling(String minimum, String value, boolean inclusive, boolean shouldPass) {
        Converter<Integer> conv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, minimum, inclusive);
        if (shouldPass) {
            assertEquals(Integer.valueOf(value), conv.convert(value));
        } else {
            assertThrows(RuntimeException.class, () -> conv.convert(value));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => min={0}, value={1}, inclusive={2}, shouldPass={3}")
    @MethodSource("floatingPointExclusiveProvider")
    void floatingPointExclusiveMinimum(String minimum, String value, boolean inclusive, boolean shouldPass) {
        Converter<Double> doubleConverter = Converters.DOUBLE_CONVERTER;
        Converter<Double> conv = Converters.minimumValueStringConverter(Comparator.naturalOrder(), doubleConverter, minimum, inclusive);
        if (shouldPass) {
            assertEquals(Double.valueOf(value), conv.convert(value));
        } else {
            assertThrows(RuntimeException.class, () -> conv.convert(value));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => value={0}, shouldPass={1}")
    @MethodSource("reverseComparatorProvider")
    void reverseComparatorInclusive(String value, boolean shouldPass) {
        // Comparator that reverses natural order
        Comparator<Integer> rev = (a, b) -> b.compareTo(a);
        Converter<Integer> conv = Converters.minimumValueStringConverter(rev, integerConverter, "10", true);
        if (shouldPass) {
            assertEquals(Integer.valueOf(value), conv.convert(value));
        } else {
            assertThrows(RuntimeException.class, () -> conv.convert(value));
        }
    }

    // -----------------------------------------------------------------
    @Test
    void delegateFailsToParseInputString() {
        Converter<Integer> conv = Converters.minimumValueStringConverter(naturalComparator, integerConverter, "10", true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("abc"));
        // The exact exception type is implementation‑specific; we verify the message mentions the integer problem.
        assertTrue(ex.getMessage().toLowerCase().contains("integer"),
                "Exception message should indicate an integer conversion problem");
    }

    // -----------------------------------------------------------------
    @Test
    void minimumStringCannotBeParsedDuringFactoryCreation() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Converters.minimumValueStringConverter(naturalComparator, integerConverter, "xyz", true));
        // Verify that the message mentions the failure to parse the minimum value
        assertTrue(ex.getMessage().toLowerCase().contains("integer"),
                "Exception message should indicate failure to convert the minimum value");
    }

    // -----------------------------------------------------------------
    @Test
    void nullComparatorThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> Converters.minimumValueStringConverter(null, integerConverter, "5", true));
    }

    // -----------------------------------------------------------------
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> Converters.minimumValueStringConverter(naturalComparator, null, "5", true));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => inclusive={0}, shouldPass={1}")
    @MethodSource("emptyStringMinimumProvider")
    void emptyStringMinimumHandling(boolean inclusive, boolean shouldPass) {
        Converter<String> stringConv = Converters.STRING_CONVERTER;
        Converter<String> conv = Converters.minimumValueStringConverter(
                Comparator.naturalOrder(),
                stringConv,
                "",
                inclusive);
        if (shouldPass) {
            assertEquals("", conv.convert(""));
        } else {
            assertThrows(RuntimeException.class, () -> conv.convert(""));
        }
    }
}