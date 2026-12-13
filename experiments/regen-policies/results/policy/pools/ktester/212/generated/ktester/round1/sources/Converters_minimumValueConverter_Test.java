package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;

class Converters_minimumValueConverter_Test {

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
        // The exact exception type depends on ConfigMessages implementation;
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
        ClassCastException ex = assertThrows(ClassCastException.class, () -> conv.convert("20"));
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
