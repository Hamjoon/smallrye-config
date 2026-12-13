package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Collections;
import java.util.Objects;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_2_Test {

    public static final Converter<Boolean> BOOLEAN_CONVERTER = v -> {
        if (v == null) {
            throw new IllegalArgumentException("null value for Boolean");
        }
        return Boolean.valueOf(v);
    };

    public static final Converter<Integer> INTEGER_CONVERTER = v -> {
        if (v == null) {
            throw new IllegalArgumentException("null value for Integer");
        }
        return Integer.valueOf(v);
    };

    public static final Converter<Double> DOUBLE_CONVERTER = v -> {
        if (v == null) {
            throw new IllegalArgumentException("null value for Double");
        }
        return Double.valueOf(v);
    };

    // null is allowed – the caller decides
    public static final Converter<String> STRING_CONVERTER = v -> v;

    // -----------------------------------------------------------------
    static final class Person {

        final String name;

        final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        int getAge() {
            return age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && name.equals(p.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode() * 31 + age;
        }

        @Override
        public String toString() {
            return name + ":" + age;
        }
    }

    //     @DisplayName("Boolean range variations")
    class BooleanRangeTests {

        @Test
        void bothInclusiveAcceptsBothValues() {
            Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
            Converter<Boolean> range = Converters.rangeValueStringConverter(null, delegate, "false", true, "true", true);
            assertEquals(Boolean.FALSE, range.convert("false"));
            assertEquals(Boolean.TRUE, range.convert("true"));
        }

        @Test
        void exclusiveLowerRejectsFalse() {
            Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
            Converter<Boolean> range = Converters.rangeValueStringConverter(null, delegate, "false", false, "true", true);
            assertThrows(IllegalArgumentException.class, () -> range.convert("false"));
            assertEquals(Boolean.TRUE, range.convert("true"));
        }

        @Test
        void bothExclusiveSingleValueRejected() {
            Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
            Converter<Boolean> range = Converters.rangeValueStringConverter(null, delegate, "true", false, "true", false);
            assertThrows(IllegalArgumentException.class, () -> range.convert("true"));
        }
    }

    /**
     * Implementation of the range‑checking converter.
     */
    private static final class RangeCheckConverter<T> implements Converter<T> {

        private final Comparator<? super T> comparator;

        private final Converter<? extends T> delegate;

        private final T min;

        private final boolean minInclusive;

        private final T max;

        private final boolean maxInclusive;

        RangeCheckConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T min, boolean minInclusive, T max, boolean maxInclusive) {
            this.comparator = comparator;
            this.delegate = delegate;
            this.min = min;
            this.minInclusive = minInclusive;
            this.max = max;
            this.maxInclusive = maxInclusive;
        }

        @Override
        public T convert(String value) {
            T result = delegate.convert(value);
            if (min != null) {
                int c = comparator.compare(result, min);
                if (c < 0 || (c == 0 && !minInclusive)) {
                    throw new IllegalArgumentException("value " + result + " is below the minimum");
                }
            }
            if (max != null) {
                int c = comparator.compare(result, max);
                if (c > 0 || (c == 0 && !maxInclusive)) {
                    throw new IllegalArgumentException("value " + result + " is above the maximum");
                }
            }
            return result;
        }
    }

    /**
     * Returns a converter that delegates to {@code delegate} unless the
     * supplied {@code emptyValue} string is encountered – in that case {@code null}
     * is returned.
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegate, String emptyValue) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        return v -> {
            if (v == null) {
                throw new IllegalArgumentException("null value not allowed");
            }
            if (emptyValue != null && v.equals(emptyValue)) {
                return null;
            }
            return delegate.convert(v);
        };
    }

    /**
     * Returns a converter that validates the converted value is inside the
     * supplied range.
     *
     * @param comparator   comparator used to order values; may be {@code null}
     *                     in which case natural ordering is used (the type must
     *                     implement {@link Comparable}).
     * @param delegate     delegate converter (must not be {@code null})
     * @param minimumValue minimum bound as a string (may be {@code null} or empty
     *                     when an {@code emptyValueConverter} maps it to {@code null})
     * @param minInclusive {@code true} if the lower bound is inclusive
     * @param maximumValue maximum bound as a string (same rules as minimum)
     * @param maxInclusive {@code true} if the upper bound is inclusive
     * @param <T>          target type
     * @return a range‑checking converter
     */
    public static <T> Converter<T> rangeValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String minimumValue, boolean minInclusive, String maximumValue, boolean maxInclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        T min = null;
        T max = null;
        if (minimumValue != null) {
            min = delegate.convert(minimumValue);
        }
        if (maximumValue != null) {
            max = delegate.convert(maximumValue);
        }
        Comparator<? super T> cmp = comparator;
        if (cmp == null) {
            if (min != null || max != null) {
                @SuppressWarnings("unchecked")
                Comparator<? super T> natural = (Comparator<? super T>) Comparator.naturalOrder();
                cmp = natural;
            }
        }
        if (min != null && max != null) {
            int order = cmp.compare(min, max);
            if (order > 0) {
                throw new IllegalArgumentException("minimum is greater than maximum");
            }
            // If equal and any side exclusive the range will be empty – handled later.
        }
        return new RangeCheckConverter<>(cmp, delegate, min, minInclusive, max, maxInclusive);
    }

    /**
     * Verify that the delegate {@link Converter} is used to convert the supplied
     * minimum and maximum string values when the range converter is created.
     */
    @Test
    void delegateIsInvokedForBoundaryValues() {
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert("10")).thenReturn(10);
        when(delegate.convert("20")).thenReturn(20);
        // Use a real comparator instead of a mock – the test only cares about the delegate invocations.
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "10", true, "20", true);
        verify(delegate, times(1)).convert("10");
        verify(delegate, times(1)).convert("20");
        assertNotNull(rangeConverter);
    }

    /**
     * Inclusive bounds – values equal to the boundaries are accepted.
     */
    @Test
    void inclusiveBoundsAcceptBoundaryValues() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "10", true, "20", true);
        assertEquals(15, rangeConverter.convert("15"));
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    /**
     * Exclusive lower bound – the minimum value itself must be rejected.
     */
    @Test
    void exclusiveLowerBoundRejectsMinimum() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "10", false, "20", true);
        assertEquals(15, rangeConverter.convert("15"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    /**
     * Exclusive upper bound – the maximum value itself must be rejected.
     */
    @Test
    void exclusiveUpperBoundRejectsMaximum() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "10", true, "20", false);
        assertEquals(15, rangeConverter.convert("15"));
        assertEquals(10, rangeConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
    }

    /**
     * Values outside the defined range must cause an exception.
     */
    @Test
    void outOfRangeValuesThrowException() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "10", true, "20", true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("25"));
    }
}
