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

class Converters_minimumValueConverter_Test {

    private static final Converter<LocalDate> LOCAL_DATE_CONVERTER = value -> LocalDate.parse(value);

    private static <T> Converter<T> mockThrowingConverter(RuntimeException toThrow) {
        @SuppressWarnings("unchecked")
        Converter<T> mock = mock(Converter.class);
        when(mock.convert(anyString())).thenThrow(toThrow);
        return mock;
    }

    /**
     * Verify that an inclusive minimum works as expected.
     */
    @Test
    void inclusiveMinimum() {
        // Use the built‑in integer converter as the delegate.
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Minimum value = 10, inclusive = true
        Converter<Integer> conv = Converters.minimumValueConverter(delegate, 10, true);
        // Values equal to or greater than the minimum should be accepted.
        assertEquals(10, conv.convert("10"));
        assertEquals(15, conv.convert("15"));
        assertEquals(100, conv.convert("100"));
        // Values below the minimum must cause an exception.
        assertThrows(IllegalArgumentException.class, () -> conv.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("-5"));
    }

    /**
     * Verify that an exclusive minimum works as expected.
     */
    @Test
    void exclusiveMinimum() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Minimum value = 10, inclusive = false
        Converter<Integer> conv = Converters.minimumValueConverter(delegate, 10, false);
        // Values strictly greater than the minimum should be accepted.
        assertEquals(11, conv.convert("11"));
        assertEquals(20, conv.convert("20"));
        // The exact minimum value must be rejected when exclusive.
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10"));
        // Values below the minimum are also rejected.
        assertThrows(IllegalArgumentException.class, () -> conv.convert("9"));
    }

    /**
     * Verify that the converter works with a different comparable type (e.g., {@code Long}).
     */
    @Test
    void minimumWithLong() {
        Converter<Long> delegate = Converters.LONG_CONVERTER;
        // Minimum value = 1_000L, inclusive = true
        Converter<Long> conv = Converters.minimumValueConverter(delegate, 1_000L, true);
        assertEquals(1_000L, conv.convert("1000"));
        assertEquals(2_000L, conv.convert("2000"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("999"));
    }

    @ParameterizedTest(name = "[{index}] value=''{0}'' inclusive={2}")
    @CsvSource({ // value, expectedResult, inclusiveFlag
    // equal to exclusive minimum -> reject
    // greater than exclusive minimum -> accept
    "b, EXCEPTION, false", // less than exclusive minimum -> reject
    "c, ACCEPT, false", "a, EXCEPTION, false" })
    void stringExclusiveMinimum(String input, String expectation, boolean inclusive) {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, "b", inclusive);
        if ("ACCEPT".equals(expectation)) {
            assertEquals(input, conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    @Test
    void booleanExclusiveMinimum() {
        Converter<Boolean> conv = Converters.minimumValueConverter(Converters.BOOLEAN_CONVERTER, true, false);
        // Exact value (true) must be rejected
        assertThrows(IllegalArgumentException.class, () -> conv.convert("true"));
        // Lower value (false) must also be rejected because false < true
        assertThrows(IllegalArgumentException.class, () -> conv.convert("false"));
    }

    @Test
    void delegateConversionErrorPropagates() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        // The underlying INTEGER_CONVERTER throws IllegalArgumentException for non‑numeric input.
        assertThrows(IllegalArgumentException.class, () -> conv.convert("abc"));
    }

    @Test
    void nullDelegateResultsInNPEOnUse() {
        // The factory does not guard against a null delegate; the NPE appears when the
        // returned converter attempts to delegate the conversion.
        Converter<Integer> conv = Converters.minimumValueConverter(null, 0, true);
        assertThrows(NullPointerException.class, () -> conv.convert("1"));
    }

    @Test
    void nullMinimumValueResultsInNPEOnUse() {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, null, true);
        // The NPE occurs when the range check tries to compare the parsed value with null.
        assertThrows(NullPointerException.class, () -> conv.convert("any"));
    }

    @Test
    void localDateExclusiveMinimum() {
        // LocalDate does not satisfy the <T extends Comparable<T>> bound, so we use the overload that
        // accepts an explicit Comparator.
        Comparator<LocalDate> comparator = (d1, d2) -> d1.compareTo(d2);
        Converter<LocalDate> conv = Converters.minimumValueConverter(comparator, LOCAL_DATE_CONVERTER, LocalDate.of(2023, 1, 1), false);
        // Exact minimum -> reject
        assertThrows(IllegalArgumentException.class, () -> conv.convert("2023-01-01"));
        // Greater than minimum -> accept
        assertEquals(LocalDate.of(2023, 1, 2), conv.convert("2023-01-02"));
        // Lower than minimum -> reject
        assertThrows(IllegalArgumentException.class, () -> conv.convert("2022-12-31"));
    }

    @Test
    void delegateReturnsNullCausesNPE() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Converter<Integer> conv = Converters.minimumValueConverter(nullReturning, 10, true);
        // The range check will attempt to compare null with the minimum value,
        // which results in a NullPointerException.
        assertThrows(NullPointerException.class, () -> conv.convert("15"));
    }

    @Test
    void delegateReturnsNullCausesNPEExclusive() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Converter<Integer> conv = Converters.minimumValueConverter(nullReturning, 10, false);
        assertThrows(NullPointerException.class, () -> conv.convert("11"));
    }

    @Test
    void delegateReturnsIncompatibleTypeCausesClassCastException() {
        @SuppressWarnings("unchecked")
        Converter<Integer> incompatible = mock(Converter.class);
        // Return a Long irrespective of input – we need an unchecked cast to satisfy the generic signature.
        when(incompatible.convert(anyString())).thenReturn((Integer) (Object) 10L);
        Converter<Integer> conv = Converters.minimumValueConverter(incompatible, 5, true);
        // Comparator.naturalOrder() cannot compare Long with Integer -> ClassCastException
        assertThrows(ClassCastException.class, () -> conv.convert("10"));
    }

    @Test
    void delegateReturnsIncompatibleTypeCausesClassCastExceptionExclusive() {
        @SuppressWarnings("unchecked")
        Converter<Integer> incompatible = mock(Converter.class);
        when(incompatible.convert(anyString())).thenReturn((Integer) (Object) 6L);
        Converter<Integer> conv = Converters.minimumValueConverter(incompatible, 5, false);
        assertThrows(ClassCastException.class, () -> conv.convert("6"));
    }

    @Test
    void inclusiveStringMinimum() {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, "b", true);
        // equal is allowed
        assertEquals("b", conv.convert("b"));
        // greater is allowed
        assertEquals("c", conv.convert("c"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("a"));
    }

    @Test
    void delegateThrowsCustomExceptionIsPropagated() {
        RuntimeException custom = new IllegalArgumentException("custom parsing error");
        Converter<Integer> conv = Converters.minimumValueConverter(mockThrowingConverter(custom), 0, true);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> conv.convert("any"));
        assertSame(custom, thrown);
    }
}
