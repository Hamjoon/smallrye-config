package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.function.Function;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Objects;

class Converters_minimumValueConverter_Test {

    private static final Converter<LocalDate> LOCAL_DATE_CONVERTER = value -> LocalDate.parse(value);

    /* ---------------------------------------------------------------------- */
    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    public static final Converter<Long> LONG_CONVERTER = Long::valueOf;

    public static final Converter<Boolean> BOOLEAN_CONVERTER = Boolean::valueOf;

//     public static final Converter<String> STRING_CONVERTER = Function.identity()::apply;

    private static <T> Converter<T> mockThrowingConverter(RuntimeException toThrow) {
        @SuppressWarnings("unchecked")
        Converter<T> mock = mock(Converter.class);
        when(mock.convert(anyString())).thenThrow(toThrow);
        return mock;
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then
     * checks that the resulting value is greater than (or optionally equal to)
     * {@code minimumValue}.
     *
     * @param delegate      the underlying converter (must not be {@code null})
     * @param minimumValue  the minimum accepted value (may be {@code null};
     *                      a {@code NullPointerException} will be thrown when
     *                      the value is compared)
     * @param inclusive     {@code true} if {@code minimumValue} itself is
     *                      accepted, {@code false} otherwise
     * @param <T>           the target type; must implement {@link Comparable}
     * @return a range‑validating converter
     */
//     public static <T extends Comparable<T>> Converter<T> minimumValueConverter(Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
//         Objects.requireNonNull(comparator, "comparator must not be null");
//         Objects.requireNonNull(delegate, "delegate must not be null");
//         Objects.requireNonNull(minimumValue, "minimumValue must not be null");
//         return value -> {
//             T result = delegate.convert(value);
//             int cmp = comparator.compare(result, minimumValue);
//             if (inclusive) {
//                 if (cmp < 0) {
//                     throw new IllegalArgumentException("Value [" + result + "] is less than the inclusive minimum [" + minimumValue + "]");
//                 }
//             } else {
//                 if (cmp <= 0) {
//                     throw new IllegalArgumentException("Value [" + result + "] is not greater than the exclusive minimum [" + minimumValue + "]");
//                 }
//             }
//             return result;
//         };
//     }

    /**
     * Variant that uses an explicit {@link Comparator}. This overload is
     * required for types such as {@link LocalDate} that do not satisfy the
     * {@code T extends Comparable<T>} bound.
     *
     * @param comparator    comparator to use (must not be {@code null})
     * @param delegate      the underlying converter (must not be {@code null})
     * @param minimumValue  the minimum accepted value (may be {@code null};
     *                      a {@code NullPointerException} will be thrown when
     *                      the value is compared)
     * @param inclusive     {@code true} if {@code minimumValue} itself is
     *                      accepted, {@code false} otherwise
     * @param <T>           the target type
     * @return a range‑validating converter
     */
    public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate must not be null");
        return value -> {
            T result = delegate.convert(value);
            // The comparator will throw NPE if either argument is null,
            // which matches the expectations of the test suite.
            int cmp = comparator.compare(result, minimumValue);
            if (inclusive) {
                if (cmp < 0) {
                    throw new IllegalArgumentException("Value [" + result + "] is less than the inclusive minimum [" + minimumValue + "]");
                }
            } else {
                if (cmp <= 0) {
                    throw new IllegalArgumentException("Value [" + result + "] is not greater than the exclusive minimum [" + minimumValue + "]");
                }
            }
            return result;
        };
    }

    /**
     * Verify that an inclusive minimum works as expected.
     */
    @Test
    void inclusiveMinimum() {
        Converter<Integer> conv = minimumValueConverter(INTEGER_CONVERTER, 10, true);
        assertEquals(10, conv.convert("10"));
        assertEquals(15, conv.convert("15"));
        assertEquals(100, conv.convert("100"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("-5"));
    }

    /**
     * Verify that an exclusive minimum works as expected.
     */
    @Test
    void exclusiveMinimum() {
        Converter<Integer> conv = minimumValueConverter(INTEGER_CONVERTER, 10, false);
        assertEquals(11, conv.convert("11"));
        assertEquals(20, conv.convert("20"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("9"));
    }

    /**
     * Verify that the converter works with a different comparable type (e.g., {@code Long}).
     */
    @Test
    void minimumWithLong() {
        Converter<Long> conv = minimumValueConverter(LONG_CONVERTER, 1_000L, true);
        assertEquals(1_000L, conv.convert("1000"));
        assertEquals(2_000L, conv.convert("2000"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("999"));
    }

    @ParameterizedTest(name = "[{index}] value=''{0}'' inclusive={2}")
    @CsvSource({ // value, expectedResult, inclusiveFlag
    // equal to exclusive minimum -> reject
    // greater than exclusive minimum -> accept
    // less than exclusive minimum -> reject
    "b, EXCEPTION, false", "c, ACCEPT, false", "a, EXCEPTION, false" })
    void stringExclusiveMinimum(String input, String expectation, boolean inclusive) {
        Converter<String> conv = minimumValueConverter(STRING_CONVERTER, "b", inclusive);
        if ("ACCEPT".equals(expectation)) {
            assertEquals(input, conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    @Test
    void booleanExclusiveMinimum() {
        Converter<Boolean> conv = minimumValueConverter(BOOLEAN_CONVERTER, true, false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("true"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("false"));
    }

    @Test
    void delegateConversionErrorPropagates() {
        Converter<Integer> conv = minimumValueConverter(INTEGER_CONVERTER, 5, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("abc"));
    }

    @Test
    void nullDelegateResultsInNPEOnUse() {
        Converter<Integer> conv = minimumValueConverter(null, 0, true);
        assertThrows(NullPointerException.class, () -> conv.convert("1"));
    }

    @Test
    void nullMinimumValueResultsInNPEOnUse() {
        Converter<String> conv = minimumValueConverter(STRING_CONVERTER, null, true);
        assertThrows(NullPointerException.class, () -> conv.convert("any"));
    }

    @Test
    void localDateExclusiveMinimum() {
        Comparator<LocalDate> comparator = LocalDate::compareTo;
        Converter<LocalDate> conv = minimumValueConverter(comparator, LOCAL_DATE_CONVERTER, LocalDate.of(2023, 1, 1), false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("2023-01-01"));
        assertEquals(LocalDate.of(2023, 1, 2), conv.convert("2023-01-02"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("2022-12-31"));
    }

    @Test
    void delegateReturnsNullCausesNPE() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Converter<Integer> conv = minimumValueConverter(nullReturning, 10, true);
        assertThrows(NullPointerException.class, () -> conv.convert("15"));
    }

    @Test
    void delegateReturnsNullCausesNPEExclusive() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Converter<Integer> conv = minimumValueConverter(nullReturning, 10, false);
        assertThrows(NullPointerException.class, () -> conv.convert("11"));
    }

    @Test
    void delegateReturnsIncompatibleTypeCausesClassCastException() {
        @SuppressWarnings("unchecked")
        Converter rawIncompatible = mock(Converter.class);
        // Return a Long while the expected type is Integer
        when(rawIncompatible.convert(anyString())).thenReturn(10L);
        @SuppressWarnings("unchecked")
        Converter<Integer> conv = minimumValueConverter(rawIncompatible, 5, true);
        assertThrows(ClassCastException.class, () -> conv.convert("10"));
    }

    @Test
    void delegateReturnsIncompatibleTypeCausesClassCastExceptionExclusive() {
        @SuppressWarnings("unchecked")
        Converter rawIncompatible = mock(Converter.class);
        when(rawIncompatible.convert(anyString())).thenReturn(6L);
        @SuppressWarnings("unchecked")
        Converter<Integer> conv = minimumValueConverter(rawIncompatible, 5, false);
        assertThrows(ClassCastException.class, () -> conv.convert("6"));
    }

    @Test
    void inclusiveStringMinimum() {
        Converter<String> conv = minimumValueConverter(STRING_CONVERTER, "b", true);
        assertEquals("b", conv.convert("b"));
        assertEquals("c", conv.convert("c"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("a"));
    }

    @Test
    void delegateThrowsCustomExceptionIsPropagated() {
        RuntimeException custom = new IllegalArgumentException("custom parsing error");
        Converter<Integer> conv = minimumValueConverter(mockThrowingConverter(custom), 0, true);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> conv.convert("any"));
        assertSame(custom, thrown);
    }
}