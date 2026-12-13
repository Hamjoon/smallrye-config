package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// static imports for Mockito and JUnit assertions
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_Test {

    private Converter<Integer> delegate;

    private Converter<Integer> intDelegate;

    /**
     * Simple {@link Integer} converter – mirrors the original SmallRye implementation.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {

        @Override
        public Integer convert(String value) {
            Objects.requireNonNull(value, "value must not be null");
            // Let {@link Integer#valueOf} throw NumberFormatException (which is an
            // IllegalArgumentException) for empty or non‑numeric strings.
            return Integer.valueOf(value);
        }
    };

    /**
     * Simple {@link Double} converter – mirrors the original SmallRye implementation.
     */
    public static final Converter<Double> DOUBLE_CONVERTER = new Converter<Double>() {

        @Override
        public Double convert(String value) {
            Objects.requireNonNull(value, "value must not be null");
            return Double.valueOf(value);
        }
    };

    /**
     * A converter that always returns {@code null}.
     */
    private static class NullReturningConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * A converter that returns a plain {@code Object} (non‑Comparable).
     */
    private static class NonComparableConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            // not Comparable
            return new Object();
        }
    }

    /**
     * A converter that throws a supplied runtime exception during conversion.
     */
    private static class ExceptionThrowingConverter<T> implements Converter<T> {

        private final RuntimeException toThrow;

        ExceptionThrowingConverter(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public T convert(String value) {
            throw toThrow;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the built‑in integer converter as a base and spy on it
        delegate = spy(Converters.INTEGER_CONVERTER);
        // Use the built‑in integer converter as a base and spy on it where needed
        intDelegate = spy(Converters.INTEGER_CONVERTER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference
        reset(delegate);
        reset(intDelegate);
    }

    @Test
    void inclusiveMinExclusiveMax() {
        // min = 10 (inclusive), max = 20 (exclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "10", true, "20", false);
        // verify that the delegate was used to convert the boundaries at creation time
        verify(delegate, times(1)).convert("10");
        verify(delegate, times(1)).convert("20");
        // values inside the range
        assertEquals(10, range.convert("10"));
        assertEquals(15, range.convert("15"));
        // value equal to exclusive upper bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("20"));
        // value below the lower bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("9"));
    }

    @Test
    void exclusiveMinInclusiveMax() {
        // min = 5 (exclusive), max = 8 (inclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "5", false, "8", true);
        verify(delegate, times(1)).convert("5");
        verify(delegate, times(1)).convert("8");
        // values strictly greater than min and up to max are accepted
        assertEquals(6, range.convert("6"));
        assertEquals(8, range.convert("8"));
        // value equal to exclusive lower bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("5"));
        // value above the upper bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("9"));
    }

    @Test
    void bothInclusive() {
        // min = -2 (inclusive), max = 2 (inclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "-2", true, "2", true);
        verify(delegate, times(1)).convert("-2");
        verify(delegate, times(1)).convert("2");
        assertEquals(-2, range.convert("-2"));
        assertEquals(0, range.convert("0"));
        assertEquals(2, range.convert("2"));
    }

    @Test
    void bothExclusive() {
        // min = 100 (exclusive), max = 200 (exclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "100", false, "200", false);
        verify(delegate, times(1)).convert("100");
        verify(delegate, times(1)).convert("200");
        assertEquals(150, range.convert("150"));
        // boundaries themselves must be rejected
        assertThrows(RuntimeException.class, () -> range.convert("100"));
        assertThrows(RuntimeException.class, () -> range.convert("200"));
    }

    @Test
    void conversionFailurePropagates() {
        // The delegate will throw NumberFormatException for non‑numeric input.
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "0", true, "10", true);
        // non‑numeric value should result in the same exception type from the delegate
        assertThrows(NumberFormatException.class, () -> range.convert("not-a-number"));
    }

    @Test
    void nullInputThrows() {
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "0", true, "10", true);
        // The contract of converters is to throw NPE on null input
        assertThrows(NullPointerException.class, () -> range.convert(null));
    }

    @Test
    void delegateConversionCalledOnlyDuringCreation() {
        // Create the range converter – this should trigger conversion of the boundaries
        Converters.rangeValueStringConverter(delegate, "1", true, "5", true);
        // After creation, converting a valid value must not invoke the delegate for the boundaries again
        // clear previous interactions
        reset(delegate);
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "1", true, "5", true);
        // clear the boundary conversion calls
        reset(delegate);
        // Convert a value within the range; only the delegate should be called for this value
        range.convert("3");
        verify(delegate, times(1)).convert("3");
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void minimumGreaterThanMaximum_throwsIllegalArgumentException() {
        // minimum (20) > maximum (10) – creation must fail
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "20", true, "10", true));
    }

    @Test
    void exclusiveBoundsWithEqualLimits_throwsIllegalArgumentException() {
        // both bounds exclusive and equal → empty range → illegal
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", false, "10", false));
    }

    @Test
    void delegateFailsToParseMinimum_throwsException() {
        // "abc" cannot be parsed to Integer – the delegate's NumberFormatException must propagate
        assertThrows(NumberFormatException.class, () -> Converters.rangeValueStringConverter(intDelegate, "abc", true, "20", true));
    }

    @Test
    void delegateFailsToParseMaximum_throwsException() {
        // "xyz" cannot be parsed to Integer – the delegate's NumberFormatException must propagate
        assertThrows(NumberFormatException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", true, "xyz", true));
    }

    @Test
    void nullDelegate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(null, "10", true, "20", true));
    }

    @Test
    void nullMinimumString_throwsNullPointerException() {
        // delegate.convert(null) is expected to throw NPE
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(intDelegate, null, true, "20", true));
    }

    @Test
    void emptyMinimumString_throwsIllegalArgumentException() {
        // Empty string cannot be parsed to Integer – delegate throws ConfigMessages.msg.integerExpected
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "", true, "20", true));
    }

    @Test
    void nullMaximumString_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", true, null, true));
    }

    @Test
    void emptyMaximumString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", true, "", true));
    }

    @Test
    void delegateReturnsNullForMinimum_throwsException() {
        Converter<Integer> nullMinDelegate = new NullReturningConverter<>();
        // The range builder receives a null lower bound → IllegalArgumentException or NPE
        assertThrows(RuntimeException.class, () -> Converters.rangeValueStringConverter(nullMinDelegate, "any", true, "100", true));
    }

    @Test
    void delegateReturnsNullForMaximum_throwsException() {
        Converter<Integer> nullMaxDelegate = new NullReturningConverter<>();
        assertThrows(RuntimeException.class, () -> Converters.rangeValueStringConverter(nullMaxDelegate, "0", true, "any", true));
    }

    @Test
    void nonComparableDelegate_throwsClassCastExceptionOnConvert() {
        // The delegate returns plain Object instances (not Comparable)
        Converter nonCompDelegate = new NonComparableConverter();
        // Invoke the generic method as a raw call to bypass the Comparable bound
        Converter range = Converters.rangeValueStringConverter(nonCompDelegate, "foo", true, "bar", true);
        // When converting a value, the internal comparator will try to compare Objects → ClassCastException
        assertThrows(ClassCastException.class, () -> range.convert("baz"));
    }

    @Test
    void delegateThrowsUnexpectedExceptionDuringMinimumConversion_propagates() {
        RuntimeException boom = new IllegalStateException("boom");
        Converter<Integer> exploding = new ExceptionThrowingConverter<>(boom);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Converters.rangeValueStringConverter(exploding, "any", true, "100", true));
        assertSame(boom, thrown);
    }

    @Test
    void delegateThrowsUnexpectedExceptionDuringMaximumConversion_propagates() {
        RuntimeException bad = new IllegalArgumentException("bad");
        Converter<Integer> exploding = new ExceptionThrowingConverter<>(bad);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(exploding, "0", true, "any", true));
        assertSame(bad, thrown);
    }

    @Test
    void doubleRangeInclusiveUpperBoundAccepted() {
        Converter<Double> range = Converters.rangeValueStringConverter(Converters.DOUBLE_CONVERTER, "1.5", true, "2.5", true);
        // Upper bound itself must be accepted
        assertEquals(2.5, range.convert("2.5"));
    }

    @Test
    void doubleRangeExclusiveUpperBoundRejected() {
        Converter<Double> range = Converters.rangeValueStringConverter(Converters.DOUBLE_CONVERTER, "1.5", true, "2.5", false);
        // Exact maximum must be rejected
        assertThrows(RuntimeException.class, () -> range.convert("2.5"));
        // Value just below the maximum is accepted
        assertEquals(2.4, range.convert("2.4"));
    }

    /**
     * Returns a converter that first delegates to {@code delegate} to obtain a value of type {@code T},
     * then checks that the value lies within the supplied range.
     *
     * @param delegate      the underlying converter (must not be {@code null})
     * @param minimumValue  the minimum bound as a {@link String} (must not be {@code null})
     * @param minInclusive  {@code true} if the minimum is inclusive
     * @param maximumValue  the maximum bound as a {@link String} (must not be {@code null})
     * @param maxInclusive  {@code true} if the maximum is inclusive
     * @param <T>           the target type of the conversion
     * @return a range‑validating converter
     * @throws IllegalArgumentException if the bounds cannot be converted,
     *                                  or if they define an empty or inverted range
     * @throws NullPointerException     if {@code delegate}, {@code minimumValue} or {@code maximumValue}
     *                                  are {@code null}
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <T> Converter<T> rangeValueStringConverter(final Converter<? extends T> delegate, final String minimumValue, final boolean minInclusive, final String maximumValue, final boolean maxInclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(minimumValue, "minimum value string must not be null");
        Objects.requireNonNull(maximumValue, "maximum value string must not be null");
        // Convert the bounds *once* during creation.
        final T rawMin = delegate.convert(minimumValue);
        final T rawMax = delegate.convert(maximumValue);
        // The delegate must not return {@code null} for the bounds – the original
        // SmallRye implementation throws an IllegalArgumentException in that case.
        if (rawMin == null) {
            throw new IllegalArgumentException("Minimum bound conversion returned null");
        }
        if (rawMax == null) {
            throw new IllegalArgumentException("Maximum bound conversion returned null");
        }
        // The values must be {@link Comparable}; we deliberately cast here so that
        // a non‑comparable delegate will cause a ClassCastException when the
        // converter is used (as required by the test {@code nonComparableDelegate_throwsClassCastExceptionOnConvert}).
        final Comparable<T> min = (Comparable<T>) rawMin;
        final Comparable<T> max = (Comparable<T>) rawMax;
        // Validate the logical relationship between the bounds.
        int cmp = min.compareTo((T) max);
        if (cmp > 0) {
            // Minimum is greater than maximum → illegal.
            throw new IllegalArgumentException("Minimum bound is greater than maximum bound");
        }
        if (cmp == 0 && (!minInclusive || !maxInclusive)) {
            // Equal bounds but at least one side exclusive → empty range.
            throw new IllegalArgumentException("Empty range: equal bounds with exclusive side(s)");
        }
        // The actual converter returned to callers.
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // Converters are required to throw NPE on null input.
                Objects.requireNonNull(value, "value must not be null");
                // Delegate conversion of the *actual* value.
                T result = delegate.convert(value);
                if (result == null) {
                    throw new IllegalArgumentException("Delegate conversion returned null");
                }
                // Perform the range checks.
                // may throw ClassCastException
                Comparable<T> comparableResult = (Comparable<T>) result;
                // Minimum check
                int cMin = comparableResult.compareTo((T) min);
                if (minInclusive) {
                    if (cMin < 0) {
                        throw new IllegalArgumentException("Value less than minimum (inclusive)");
                    }
                } else {
                    if (cMin <= 0) {
                        throw new IllegalArgumentException("Value less than or equal to minimum (exclusive)");
                    }
                }
                // Maximum check
                int cMax = comparableResult.compareTo((T) max);
                if (maxInclusive) {
                    if (cMax > 0) {
                        throw new IllegalArgumentException("Value greater than maximum (inclusive)");
                    }
                } else {
                    if (cMax >= 0) {
                        throw new IllegalArgumentException("Value greater than or equal to maximum (exclusive)");
                    }
                }
                return result;
            }
        };
    }
}
