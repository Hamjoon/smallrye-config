package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;

class Converters_minimumValueConverter_Test {

    /**
     * Converter for {@link Integer} values.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer: " + value, e);
        }
    };

    /**
     * Converter for {@link String} values (identity).
     */
    public static final Converter<String> STRING_CONVERTER = value -> value;

    /**
     * Converter for {@link Double} values.
     */
    public static final Converter<Double> DOUBLE_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        try {
            return Double.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid double: " + value, e);
        }
    };

    /**
     * Converter that delegates to another converter and then checks that the
     * result is not below a configured minimum value.
     *
     * @param <T> target type
     */
    static final class RangeCheckConverter<T> implements Converter<T> {

        // may be null → natural order
        private final Comparator<? super T> comparator;

        private final Converter<? extends T> delegate;

        private final T minimum;

        private final boolean inclusive;

        RangeCheckConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimum, boolean inclusive) {
            this.comparator = comparator;
            this.delegate = delegate;
            this.minimum = minimum;
            this.inclusive = inclusive;
        }

        @Override
        public T convert(String value) {
            // Let the delegate do its work – any RuntimeException is propagated.
            T result = delegate.convert(value);
            // If there is no lower bound, simply return the delegate result.
            if (minimum == null) {
                return result;
            }
            // A null result cannot be compared – treat it as a range violation.
            if (result == null) {
                throw new RuntimeException("Converted value is null but a minimum of " + minimum + " is required");
            }
            int cmp = compare(result, minimum);
            // cmp < 0 → result is less than the minimum
            // cmp == 0 and not inclusive → also a violation
            if (cmp < 0 || (!inclusive && cmp == 0)) {
                String inc = inclusive ? "inclusive" : "exclusive";
                throw new RuntimeException("Value '" + result + "' does not satisfy the " + inc + " minimum requirement of " + minimum);
            }
            return result;
        }

        @SuppressWarnings("unchecked")
        private int compare(T a, T b) {
            if (comparator != null) {
                return comparator.compare(a, b);
            }
            // Fall back to natural ordering – we assume the type implements Comparable.
            if (a instanceof Comparable) {
                return ((Comparable<T>) a).compareTo(b);
            }
            // If we cannot compare, let the ClassCastException surface.
            throw new ClassCastException("Cannot compare values of type " + a.getClass());
        }
    }

    /**
     * Returns a converter that validates the converted value against a minimum
     * bound using the natural ordering of the type.
     *
     * @param delegate      the delegate converter (must not be {@code null})
     * @param minimumValue  the minimum value (may be {@code null} – no lower bound)
     * @param inclusive     {@code true} if the bound is inclusive
     * @param <T>           target type
     * @return a range‑checking converter
     */
    public static <T> Converter<T> minimumValueConverter(Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        return minimumValueConverter(null, delegate, minimumValue, inclusive);
    }

    /**
     * Returns a converter that validates the converted value against a minimum
     * bound using the supplied comparator.
     *
     * @param comparator    comparator to use (must not be {@code null})
     * @param delegate      the delegate converter (must not be {@code null})
     * @param minimumValue  the minimum value (may be {@code null} – no lower bound)
     * @param inclusive     {@code true} if the bound is inclusive
     * @param <T>           target type
     * @return a range‑checking converter
     */
    public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        if (delegate == null) {
            throw new NullPointerException("Delegate converter must not be null");
        }
        // The comparator may be null – in that case we fall back to natural order.
        return new RangeCheckConverter<>(comparator, delegate, minimumValue, inclusive);
    }

    /**
     * When the value is greater than the minimum, conversion succeeds.
     */
    @Test
    void testValueGreaterThanMinimum() {
        // minimum = 10, inclusive = true
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(delegate, 10, true);
        assertEquals(15, conv.convert("15"));
    }

    /**
     * When the value is exactly the minimum and the range is inclusive,
     * conversion succeeds.
     */
    @Test
    void testValueEqualToMinimumInclusive() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(delegate, 10, true);
        assertEquals(10, conv.convert("10"));
    }

    /**
     * When the value is exactly the minimum but the range is exclusive,
     * conversion must fail.
     */
    @Test
    void testValueEqualToMinimumExclusive() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(delegate, 10, false);
        assertThrows(RuntimeException.class, () -> conv.convert("10"));
    }

    /**
     * When the value is lower than the minimum, conversion must fail regardless
     * of inclusivity.
     */
    @Test
    void testValueBelowMinimum() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> convInclusive = Converters.minimumValueConverter(delegate, 10, true);
        Converter<Integer> convExclusive = Converters.minimumValueConverter(delegate, 10, false);
        assertThrows(RuntimeException.class, () -> convInclusive.convert("5"));
        assertThrows(RuntimeException.class, () -> convExclusive.convert("5"));
    }

    /**
     * Verify that the converter works with a custom comparator (e.g. reverse order)
     * by delegating to the overload that accepts a comparator.
     */
    @Test
    void testCustomComparator() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Comparator that reverses natural order – minimum becomes maximum in natural terms
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Converter<Integer> conv = Converters.minimumValueConverter(reverse, delegate, 20, true);
        // With reverse order, the “minimum” is actually the highest allowed value.
        // Values greater than 20 should be rejected.
        // 10 <= 20 in reverse order → accepted
        assertEquals(10, conv.convert("10"));
        // 30 > 20 → rejected
        assertThrows(RuntimeException.class, () -> conv.convert("30"));
    }

    /**
     * Inclusive minimum – value lower than the bound must be rejected.
     */
    @Test
    void inclusiveMinimum_ValueLowerThanBound_ShouldThrow() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("9"));
        assertTrue(ex.getMessage().toLowerCase().contains("minimum"));
    }

    /**
     * Exclusive minimum – value equal to the bound must be rejected.
     */
    @Test
    void exclusiveMinimum_ValueEqualToBound_ShouldThrow() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("10"));
        assertTrue(ex.getMessage().toLowerCase().contains("minimum"));
    }

    /**
     * Exclusive minimum – value greater than the bound should succeed.
     */
    @Test
    void exclusiveMinimum_ValueGreaterThanBound_ShouldSucceed() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        assertEquals(11, conv.convert("11"));
    }

    /**
     * Delegate conversion error (non‑numeric input) must propagate as an
     * {@link IllegalArgumentException} (or a subclass) wrapped in a
     * {@link RuntimeException}.
     */
    @Test
    void delegateConversionError_PropagatesException() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 0, true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("abc"));
        // The exact exception type depends on the delegate implementation;
        // we only assert that the message mentions the expected type.
        assertTrue(ex.getMessage().toLowerCase().contains("integer"));
    }

    /**
     * Null minimum value – the converter should behave as if there is no lower bound.
     */
    @Test
    void nullMinimum_NoLowerBound_AllValuesAccepted() {
        @SuppressWarnings("unchecked")
        Converter<Integer> conv = (Converter<Integer>) Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, null, true);
        assertEquals(-100, conv.convert("-100"));
        assertEquals(0, conv.convert("0"));
        assertEquals(12345, conv.convert("12345"));
    }

    /**
     * Verify that the factory method returns an instance of the internal
     * {@code RangeCheckConverter} class.
     */
    @Test
    void returnedConverter_isRangeCheckConverter() throws Exception {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        // The concrete class is package‑private; we check its simple name via reflection.
        Class<?> clazz = conv.getClass();
        assertEquals("RangeCheckConverter", clazz.getSimpleName(), "Expected a RangeCheckConverter implementation");
    }

    /**
     * Null delegate should cause a {@link NullPointerException} immediately.
     */
    @Test
    void nullDelegate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.minimumValueConverter(null, 5, true));
    }

    /**
     * String delegate with inclusive minimum – lexicographic ordering checks.
     */
    @Test
    void stringInclusiveMinimum_OrderingChecks() {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, "apple", true);
        assertEquals("apple", conv.convert("apple"));
        assertEquals("banana", conv.convert("banana"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("aardvark"));
        assertTrue(ex.getMessage().toLowerCase().contains("minimum"));
    }

    /**
     * Double exclusive minimum – equal value must be rejected.
     */
    @Test
    void doubleExclusiveMinimum_ValueEqual_ShouldReject() {
        Converter<Double> conv = Converters.minimumValueConverter(Converters.DOUBLE_CONVERTER, 3.14, false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("3.14"));
        assertTrue(ex.getMessage().toLowerCase().contains("minimum"));
    }

    /**
     * Double exclusive minimum – greater value must be accepted.
     */
    @Test
    void doubleExclusiveMinimum_ValueGreater_ShouldAccept() {
        Converter<Double> conv = Converters.minimumValueConverter(Converters.DOUBLE_CONVERTER, 3.14, false);
        assertEquals(3.1415, conv.convert("3.1415"));
    }

    /**
     * Delegate that returns {@code null} while a non‑null minimum is defined.
     * The range check must fail (null cannot be compared).
     */
    @Test
    void delegateReturnsNull_WithMinimum_ShouldThrow() {
        @SuppressWarnings("unchecked")
        Converter<String> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Converter<String> conv = Converters.minimumValueConverter(nullReturning, "z", true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("any"));
        assertTrue(ex.getMessage().toLowerCase().contains("minimum"));
    }

    /**
     * Delegate that throws an unexpected runtime exception – the exception must
     * propagate unchanged.
     */
    @Test
    void delegateThrowsUnexpectedRuntimeException_Propagates() {
        @SuppressWarnings("unchecked")
        Converter<String> exceptionThrowing = mock(Converter.class);
        when(exceptionThrowing.convert(anyString())).thenThrow(new IllegalStateException("boom"));
        Converter<String> conv = Converters.minimumValueConverter(exceptionThrowing, "z", true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> conv.convert("any"));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Minimum value type mismatch – the comparator will attempt to compare
     * incompatible types, resulting in {@link ClassCastException}.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void minimumValueTypeMismatch_ShouldThrowClassCastException() {
        // Delegate converts to Integer, but we pass a String as the minimum.
        // Use raw types to bypass compile‑time generic checks.
        Converter rawDelegate = Converters.INTEGER_CONVERTER;
        Converter conv = Converters.minimumValueConverter(rawDelegate, "not-a-number", true);
        // The conversion itself succeeds, but the range check fails due to type mismatch.
        assertThrows(ClassCastException.class, () -> conv.convert("20"));
    }

    /**
     * Null minimum with delegate conversion error – the conversion error must still
     * be propagated even though there is no lower bound.
     */
    @Test
    void nullMinimum_DelegateConversionError_Propagates() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, null, true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> conv.convert("abc"));
        assertTrue(ex.getMessage().toLowerCase().contains("integer"));
    }

    /**
     * Verify that the overload accepting a {@link Comparator} also returns a
     * {@code RangeCheckConverter} instance.
     */
    @Test
    void comparatorOverload_ReturnsRangeCheckConverter() throws Exception {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.minimumValueConverter(natural, Converters.INTEGER_CONVERTER, 5, true);
        assertEquals("RangeCheckConverter", conv.getClass().getSimpleName());
    }
}
