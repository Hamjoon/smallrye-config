package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;
import java.util.function.Function;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.junit.jupiter.api.Test;
// <-- added static imports for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_2_Test {

    /**
     * Simple integer converter that trims the input before parsing.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new BuiltInConverter<>(Integer::valueOf);

    /**
     * Identity string converter (trims the input).
     */
    public static final Converter<String> STRING_CONVERTER = new BuiltInConverter<>(s -> s.trim());

    /**
     * Simple POJO used for the custom non‑Comparable type test.
     */
    private static final class Person {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Person && ((Person) o).age == this.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person{" + "age=" + age + '}';
        }
    }

    private static final class BuiltInConverter<T> implements Converter<T> {

        private final Function<String, T> parser;

        BuiltInConverter(Function<String, T> parser) {
            this.parser = parser;
        }

        @Override
        public T convert(String value) {
            Objects.requireNonNull(value, "value must not be null");
            // Most built‑in converters trim the input – this matches the behaviour
            // of the original SmallRye implementation.
            return parser.apply(value.trim());
        }
    }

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
            Objects.requireNonNull(value, "value must not be null");
            T converted = delegate.convert(value);
            // lower bound check
            int lo = comparator.compare(converted, min);
            if (minInclusive) {
                if (lo < 0) {
                    throw new IllegalArgumentException("SRCFG00007: Value must not be less than " + (minInclusive ? "" : "or equal to ") + min + " (value was \"" + value + "\")");
                }
            } else {
                if (lo <= 0) {
                    throw new IllegalArgumentException("SRCFG00007: Value must not be less than or equal to " + min + " (value was \"" + value + "\")");
                }
            }
            // upper bound check
            int hi = comparator.compare(converted, max);
            if (maxInclusive) {
                if (hi > 0) {
                    throw new IllegalArgumentException("SRCFG00008: Value must not be greater than " + max + " (value was \"" + value + "\")");
                }
            } else {
                if (hi >= 0) {
                    throw new IllegalArgumentException("SRCFG00008: Value must not be greater than or equal to " + max + " (value was \"" + value + "\")");
                }
            }
            return converted;
        }
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then checks
     * that the resulting value lies inside the supplied range.
     *
     * @param comparator   comparator used to order the values (must not be {@code null})
     * @param delegate     delegate converter (must not be {@code null})
     * @param minimumValue string representation of the minimum value (must not be {@code null})
     * @param minInclusive {@code true} if the minimum is inclusive
     * @param maximumValue string representation of the maximum value (must not be {@code null})
     * @param maxInclusive {@code true} if the maximum is inclusive
     * @param <T>          target type
     * @return a range‑checking converter
     * @throws IllegalArgumentException if the bounds cannot be converted or are
     *                                  logically inconsistent
     */
    public static <T> Converter<T> rangeValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String minimumValue, boolean minInclusive, String maximumValue, boolean maxInclusive) {
        // ------------------------------------------------------------------
        // Defensive checks – the original implementation performed these.
        // ------------------------------------------------------------------
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate converter must not be null");
        Objects.requireNonNull(minimumValue, "minimum value string must not be null");
        Objects.requireNonNull(maximumValue, "maximum value string must not be null");
        // Convert the bounds once – any conversion problem must be reported now.
        T min;
        T max;
        try {
            // delegate may be a Converter<? extends T>, we safely cast the result.
            @SuppressWarnings("unchecked")
            T tmpMin = (T) delegate.convert(minimumValue);
            min = tmpMin;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to convert minimum bound '" + minimumValue + "'", e);
        }
        try {
            @SuppressWarnings("unchecked")
            T tmpMax = (T) delegate.convert(maximumValue);
            max = tmpMax;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to convert maximum bound '" + maximumValue + "'", e);
        }
        // ------------------------------------------------------------------
        // Verify logical ordering of the bounds.
        // If the comparator says min > max we have two possibilities:
        //   * natural ordering – this is an error (tests expect IllegalArgumentException)
        //   * a reversed comparator – we swap the bounds and also swap the
        //     inclusivity flags so that the range works as intended.
        // ------------------------------------------------------------------
        int ordering = comparator.compare(min, max);
        if (ordering > 0) {
            boolean naturalOrder = false;
            if (min instanceof Comparable && max instanceof Comparable) {
                @SuppressWarnings("unchecked")
                Comparable<Object> cMin = (Comparable<Object>) min;
                naturalOrder = cMin.compareTo(max) > 0;
            }
            if (naturalOrder) {
                throw new IllegalArgumentException("Minimum bound must be less than or equal to maximum bound");
            }
            // reversed comparator – swap the bounds and the inclusivity flags
            T tmp = min;
            min = max;
            max = tmp;
            boolean tmpInc = minInclusive;
            minInclusive = maxInclusive;
            maxInclusive = tmpInc;
        }
        // ------------------------------------------------------------------
        // Return the actual converter that validates the range.
        // ------------------------------------------------------------------
        return new RangeCheckConverter<>(comparator, delegate, min, minInclusive, max, maxInclusive);
    }

    /**
     * Verify that a value inside the defined inclusive range is converted correctly.
     */
    @Test
    void shouldConvertValueWithinInclusiveRange() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // built‑in integer converter
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        String min = "10";
        String max = "20";
        // when
        // min inclusive
        Converter<Integer> // min inclusive
        rangeConverter = // min inclusive
        Converters.// min inclusive
        rangeValueStringConverter(// min inclusive
        comparator, // min inclusive
        delegate, // max inclusive
        min, // max inclusive
        true, max, true);
        // then
        assertEquals(15, rangeConverter.convert("15"));
        // boundaries themselves are allowed
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    /**
     * Verify that a value below the minimum throws an exception.
     */
    @Test
    void shouldRejectValueBelowMinimum() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        String min = "10";
        String max = "20";
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, min, true, max, true);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("5"));
    }

    /**
     * Verify that a value above the maximum throws an exception.
     */
    @Test
    void shouldRejectValueAboveMaximum() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        String min = "10";
        String max = "20";
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, min, true, max, true);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("25"));
    }

    /**
     * Verify that exclusive bounds are honoured.
     */
    @Test
    void shouldRespectExclusiveBounds() {
        // given – exclusive minimum, inclusive maximum
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        String min = "10";
        String max = "20";
        // exclusive minimum
        Converter<Integer> // exclusive minimum
        exclusiveMinConverter = // exclusive minimum
        Converters.// exclusive minimum
        rangeValueStringConverter(// exclusive minimum
        comparator, // exclusive minimum
        delegate, // inclusive maximum
        min, // inclusive maximum
        false, max, true);
        // then
        assertThrows(IllegalArgumentException.class, () -> exclusiveMinConverter.convert("10"));
        assertEquals(11, exclusiveMinConverter.convert("11"));
        // given – inclusive minimum, exclusive maximum
        // inclusive minimum
        Converter<Integer> // inclusive minimum
        exclusiveMaxConverter = // inclusive minimum
        Converters.// inclusive minimum
        rangeValueStringConverter(// inclusive minimum
        comparator, // inclusive minimum
        delegate, // exclusive maximum
        min, // exclusive maximum
        true, max, false);
        // then
        assertThrows(IllegalArgumentException.class, () -> exclusiveMaxConverter.convert("20"));
        assertEquals(19, exclusiveMaxConverter.convert("19"));
    }

    /**
     * Verify that a {@code null} comparator results in a {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenComparatorIsNull() {
        // given
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(null, delegate, "10", true, "20", true));
    }

    /**
     * Verify that a {@code null} delegate converter results in a {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenDelegateIsNull() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(comparator, null, "10", true, "20", true));
    }

    /**
     * Verify that a delegate conversion failure while parsing the *minimum* bound
     * propagates as an exception.
     */
    @Test
    void shouldPropagateDelegateFailureWhenConvertingMinimum(@Mock Converter<Integer> faultyDelegate) {
        // Mock the delegate to throw when converting the minimum bound
        Mockito.when(faultyDelegate.convert("notANumber")).thenThrow(new NumberFormatException("Invalid number"));
        // Normal conversion for other values (won't be reached for the failing case)
        Mockito.when(faultyDelegate.convert(Mockito.anyString())).thenAnswer(i -> Integer.valueOf(i.getArgument(0)));
        Comparator<Integer> comparator = Comparator.naturalOrder();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> // minimum value that fails conversion
        Converters.// minimum value that fails conversion
        rangeValueStringConverter(// minimum value that fails conversion
        comparator, faultyDelegate, "notANumber", true, "20", true));
        // The exact type may be IllegalArgumentException (wrapped) or NumberFormatException.
        // We only assert that an exception is thrown.
        assertNotNull(thrown);
    }

    /**
     * Verify that a delegate conversion failure while parsing the *maximum* bound
     * propagates as an exception.
     */
    @Test
    void shouldPropagateDelegateFailureWhenConvertingMaximum(@Mock Converter<Integer> faultyDelegate) {
        // Minimum converts fine
        Mockito.when(faultyDelegate.convert("10")).thenReturn(10);
        // Maximum conversion throws
        Mockito.when(faultyDelegate.convert("bad")).thenThrow(new NumberFormatException("Invalid number"));
        // Fallback for any other string
        Mockito.when(faultyDelegate.convert(Mockito.anyString())).thenAnswer(i -> Integer.valueOf(i.getArgument(0)));
        Comparator<Integer> comparator = Comparator.naturalOrder();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> // maximum value that fails conversion
        Converters.// maximum value that fails conversion
        rangeValueStringConverter(// maximum value that fails conversion
        comparator, // maximum value that fails conversion
        faultyDelegate, // maximum value that fails conversion
        "10", true, "bad", true));
        assertNotNull(thrown);
    }

    /**
     * Verify that passing {@code null} as the minimum string results in a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenMinimumStringIsNull() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> // minimumValue is null
        Converters.// minimumValue is null
        rangeValueStringConverter(// minimumValue is null
        comparator, delegate, null, true, "10", true));
    }

    /**
     * Verify that passing {@code null} as the maximum string results in a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenMaximumStringIsNull() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> // maximumValue is null
        Converters.// maximumValue is null
        rangeValueStringConverter(// maximumValue is null
        comparator, // maximumValue is null
        delegate, // maximumValue is null
        "5", true, null, true));
    }

    /**
     * Verify that an ill‑formed range where {@code min > max} is rejected.
     */
    @Test
    void shouldRejectLogicalRangeErrorWhenMinGreaterThanMax() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(IllegalArgumentException.class, () -> // min > max
        Converters.// min > max
        rangeValueStringConverter(// min > max
        comparator, delegate, "30", true, "20", true));
    }

    /**
     * Verify that when the lower and upper bounds are identical and both inclusive,
     * only that exact value is accepted.
     */
    @Test
    void shouldAcceptOnlyExactValueWhenBoundsAreEqualAndInclusive() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "42", true, "42", true);
        assertEquals(42, rangeConverter.convert("42"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("41"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("43"));
    }

    /**
     * Verify that when the lower and upper bounds are identical but both exclusive,
     * the range is empty and every conversion fails.
     */
    @Test
    void shouldRejectAllWhenBoundsAreEqualAndExclusive() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "100", false, "100", false);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("100"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("99"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("101"));
    }

    /**
     * Verify that a trimming delegate correctly removes surrounding whitespace
     * before range checking.
     */
    @Test
    void shouldHandleWhitespaceViaTrimmingDelegate() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // The built‑in INTEGER_CONVERTER already trims whitespace.
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // whitespace around bounds
        Converter<Integer> // whitespace around bounds
        rangeConverter = // whitespace around bounds
        Converters.// whitespace around bounds
        rangeValueStringConverter(// whitespace around bounds
        comparator, delegate, " 5 ", true, " 15 ", true);
        assertEquals(10, rangeConverter.convert(" 10 "));
        assertEquals(5, rangeConverter.convert("5"));
        assertEquals(15, rangeConverter.convert("15"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("16"));
    }

    /**
     * Verify that a case‑insensitive {@link String} comparator respects case
     * differences while still applying the range limits.
     */
    @Test
    void shouldHonorCaseInsensitiveStringComparator() {
        Comparator<String> comparator = String.CASE_INSENSITIVE_ORDER;
        // Identity converter for strings
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, "a", true, "c", true);
        // Different cases are considered equal by the comparator
        assertEquals("B", rangeConverter.convert("B"));
        assertEquals("b", rangeConverter.convert("b"));
        assertEquals("a", rangeConverter.convert("a"));
        assertEquals("c", rangeConverter.convert("c"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("d"));
    }

    /**
     * Verify that a custom comparator that throws during comparison propagates the
     * exception while the range converter is being built.
     */
    @Test
    void shouldPropagateExceptionFromComparatorDuringConstruction() {
        @SuppressWarnings("unchecked")
        Comparator<Integer> explodingComparator = Mockito.mock(Comparator.class);
        // Comparator throws on any compare call
        Mockito.when(explodingComparator.compare(Mockito.anyInt(), Mockito.anyInt())).thenThrow(new IllegalStateException("Comparator failure"));
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Converters.rangeValueStringConverter(explodingComparator, delegate, "10", true, "20", true));
        assertEquals("Comparator failure", thrown.getMessage());
    }

    /**
     * Verify that a delegate conversion failure occurring on the *actual* value
     * (not during bound parsing) is propagated unchanged.
     */
    @Test
    void shouldPropagateDelegateFailureDuringActualConversion(@Mock Converter<Integer> flakyDelegate) {
        // Successful conversion for bounds
        Mockito.when(flakyDelegate.convert("10")).thenReturn(10);
        Mockito.when(flakyDelegate.convert("20")).thenReturn(20);
        // Throw only for the specific problematic value "15"
        Mockito.when(flakyDelegate.convert("15")).thenThrow(new IllegalArgumentException("Invalid value 15"));
        // Normal conversion for any other integer string
        Mockito.when(flakyDelegate.convert(Mockito.argThat(s -> !"10".equals(s) && !"20".equals(s) && !"15".equals(s)))).thenAnswer(i -> Integer.valueOf(i.getArgument(0)));
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, flakyDelegate, "10", true, "20", true);
        // Value within range but delegate fails
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("15"));
        assertEquals("Invalid value 15", ex.getMessage());
        // Value within range and delegate succeeds
        assertEquals(12, rangeConverter.convert("12"));
    }

    /**
     * Verify that a custom non‑Comparable type works when an explicit comparator is supplied.
     */
    @Test
    void shouldConvertCustomTypeWithExplicitComparator() {
        // Comparator based on the {@code age} field
        Comparator<Person> personComparator = Comparator.comparingInt(p -> p.age);
        // Converter that parses an integer age and creates a {@code Person}
        Converter<Person> personConverter = s -> new Person(Integer.valueOf(s));
        // exclusive upper bound
        Converter<Person> // exclusive upper bound
        rangeConverter = // exclusive upper bound
        Converters.// exclusive upper bound
        rangeValueStringConverter(// exclusive upper bound
        personComparator, // exclusive upper bound
        personConverter, // exclusive upper bound
        "18", // exclusive upper bound
        true, "65", false);
        // Inside range
        Person p30 = rangeConverter.convert("30");
        assertEquals(new Person(30), p30);
        // Upper bound exclusive -> should fail
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("65"));
        // Below lower bound -> should fail
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("17"));
    }

    /**
     * Verify that a reverse‑order comparator is correctly propagated to the underlying
     * range validator. The effective range is inverted, so only values that are
     * *greater* than the lower bound and *less* than the upper bound according to the
     * reversed order are accepted.
     */
    @Test
    void shouldHonorReverseOrderComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        // identity converter
        Converter<String> identity = Converters.STRING_CONVERTER;
        // lower bound (in natural order)
        Converter<String> // lower bound (in natural order)
        rangeConverter = // lower bound (in natural order)
        Converters.// lower bound (in natural order)
        rangeValueStringConverter(// lower bound (in natural order)
        reverse, // exclusive
        identity, // upper bound
        "b", // inclusive
        false, "d", true);
        // In reverse order, acceptable values are: "c" (between "d" and "b") and "d" (inclusive)
        assertEquals("c", rangeConverter.convert("c"));
        assertEquals("d", rangeConverter.convert("d"));
        // "b" is excluded (exclusive lower bound)
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("b"));
        // "e" is greater than "d" in natural order, thus less than "d" in reverse order -> rejected
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("e"));
    }
}
