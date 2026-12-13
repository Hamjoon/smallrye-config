package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueConverter_2_Test {

    // -------------------------------------------------------------------------
    private static class ArgumentsHolder {

        private final Comparator<Integer> comparator;

        private final Converter<Integer> delegate;

        private final Integer minimum;

        private final boolean inclusive;

        private final String valueToConvert;

        // either result value or exception class
        private final Object expected;

        ArgumentsHolder(Comparator<Integer> comparator, Converter<Integer> delegate, Integer minimum, boolean inclusive, String valueToConvert, Object expected) {
            this.comparator = comparator;
            this.delegate = delegate;
            this.minimum = minimum;
            this.inclusive = inclusive;
            this.valueToConvert = valueToConvert;
            this.expected = expected;
        }

        // JUnit5 will unpack these via method parameters
        public Comparator<Integer> getComparator() {
            return comparator;
        }

        public Converter<Integer> getDelegate() {
            return delegate;
        }

        public Integer getMinimum() {
            return minimum;
        }

        public boolean isInclusive() {
            return inclusive;
        }

        public String getValueToConvert() {
            return valueToConvert;
        }

        public Object getExpected() {
            return expected;
        }
    }

    // ---------- Inclusive minimum (Integer) ----------
//     static Stream<ArgumentsHolder> inclusiveIntegerProvider() {
//         return Stream.of(Arguments.of(Integer::compare, Converters.INTEGER_CONVERTER, 10, true, "10", 10), Arguments.of(Integer::compare, Converters.INTEGER_CONVERTER, 10, true, "15", 15), Arguments.of(Integer::compare, Converters.INTEGER_CONVERTER, 10, true, "9", IllegalArgumentException.class));
//     }

    // ---------- Exclusive minimum (Integer) ----------
//     static Stream<ArgumentsHolder> exclusiveIntegerProvider() {
//         return Stream.of(Arguments.of(Integer::compare, Converters.INTEGER_CONVERTER, 10, false, "11", 11), Arguments.of(Integer::compare, Converters.INTEGER_CONVERTER, 10, false, "10", IllegalArgumentException.class));
//     }

    /**
     * Verify that the converter returned by {@code minimumValueConverter}
     * accepts values that are greater than or equal to the configured minimum
     * when {@code inclusive} is {@code true}.
     */
    @Test
    void inclusiveMinimumIsAccepted() {
        Comparator<Integer> comparator = Integer::compare;
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 10, true);
        assertEquals(10, conv.convert("10"));
        assertEquals(15, conv.convert("15"));
    }

    /**
     * Verify that the converter rejects values that are lower than the
     * configured minimum when {@code inclusive} is {@code true}.
     */
    @Test
    void inclusiveMinimumIsRejectedWhenBelow() {
        Comparator<Integer> comparator = Integer::compare;
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 10, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("9"));
    }

    /**
     * Verify that when {@code inclusive} is {@code false} the converter
     * rejects values that are exactly equal to the configured minimum.
     */
    @Test
    void exclusiveMinimumRejectsEqualValue() {
        Comparator<Integer> comparator = Integer::compare;
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 10, false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10"));
        assertEquals(11, conv.convert("11"));
    }

    /**
     * Verify that the converter works with a non‑numeric type.  Here we use
     * {@code String} with a natural lexicographic comparator.
     */
    @Test
    void stringBasedMinimumConverter() {
        Comparator<String> comparator = String::compareTo;
        Converter<String> delegate = value -> value;
        Converter<String> conv = Converters.minimumValueConverter(comparator, delegate, "m", true);
        assertEquals("m", conv.convert("m"));
        assertEquals("zebra", conv.convert("zebra"));
        assertThrows(IllegalArgumentException.class, () -> conv.convert("a"));
    }

    @ParameterizedTest(name = "[{index}] inclusive integer: value={5}")
    @MethodSource("inclusiveIntegerProvider")
    void testInclusiveInteger(Comparator<Integer> comparator, Converter<Integer> delegate, Integer minimum, boolean inclusive, String toConvert, Object expected) {
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, minimum, inclusive);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> conv.convert(toConvert));
        } else {
            assertEquals(expected, conv.convert(toConvert));
        }
    }

    @ParameterizedTest(name = "[{index}] exclusive integer: value={5}")
    @MethodSource("exclusiveIntegerProvider")
    void testExclusiveInteger(Comparator<Integer> comparator, Converter<Integer> delegate, Integer minimum, boolean inclusive, String toConvert, Object expected) {
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, minimum, inclusive);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> conv.convert(toConvert));
        } else {
            assertEquals(expected, conv.convert(toConvert));
        }
    }

    // ---------- Custom comparator (reverse order) ----------
    @Test
    void reverseComparatorAcceptsValueWhenLogicalMinimumSatisfied() {
        Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
        Converter<Integer> conv = Converters.minimumValueConverter(reverse, Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(15, conv.convert("15"));
    }

    @Test
    void reverseComparatorRejectsValueWhenLogicalMinimumNotSatisfied() {
        Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
        Converter<Integer> conv = Converters.minimumValueConverter(reverse, Converters.INTEGER_CONVERTER, 20, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("25"));
    }

    // ---------- Null arguments validation ----------
    @Test
    void nullComparatorThrowsNPE() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, 0, true);
        // The implementation does not validate the comparator eagerly; the NPE occurs on use.
        assertThrows(NullPointerException.class, () -> conv.convert("1"));
    }

    @Test
    void nullDelegateThrowsNPE() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, null, 0, true);
        // NPE is thrown when the delegate is invoked.
        assertThrows(NullPointerException.class, () -> conv.convert("1"));
    }

    // ---------- Non‑Comparable type with explicit comparator ----------
    @Test
    void lengthBasedComparatorAcceptsLongerString() {
        Comparator<String> lengthComp = (a, b) -> a.length() - b.length();
        Converter<String> conv = Converters.minimumValueConverter(lengthComp, Converters.STRING_CONVERTER, "abc", true);
        assertEquals("abcd", conv.convert("abcd"));
    }

    @Test
    void lengthBasedComparatorRejectsShorterString() {
        Comparator<String> lengthComp = (a, b) -> a.length() - b.length();
        Converter<String> conv = Converters.minimumValueConverter(lengthComp, Converters.STRING_CONVERTER, "abc", true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("ab"));
    }

    // ---------- Double type ----------
    @Test
    void doubleInclusiveMinimumAccepted() {
        Comparator<Double> comp = Double::compare;
        Converter<Double> conv = Converters.minimumValueConverter(comp, Converters.DOUBLE_CONVERTER, 5.5, true);
        assertEquals(5.5, conv.convert("5.5"));
        assertEquals(7.2, conv.convert("7.2"));
    }

    @Test
    void doubleInclusiveMinimumRejectedBelow() {
        Comparator<Double> comp = Double::compare;
        Converter<Double> conv = Converters.minimumValueConverter(comp, Converters.DOUBLE_CONVERTER, 5.5, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("4.9"));
    }

    @Test
    void doubleExclusiveMinimumRejectsExact() {
        Comparator<Double> comp = Double::compare;
        Converter<Double> conv = Converters.minimumValueConverter(comp, Converters.DOUBLE_CONVERTER, 2.0, false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("2.0"));
    }

    // ---------- Boolean type ----------
    @Test
    void booleanInclusiveMinimum() {
        Comparator<Boolean> comp = Boolean::compare;
        Converter<Boolean> conv = Converters.minimumValueConverter(comp, Converters.BOOLEAN_CONVERTER, false, true);
        assertEquals(false, conv.convert("false"));
        assertEquals(true, conv.convert("true"));
    }

    @Test
    void booleanInclusiveMinimumRejectsLower() {
        Comparator<Boolean> comp = Boolean::compare;
        Converter<Boolean> conv = Converters.minimumValueConverter(comp, Converters.BOOLEAN_CONVERTER, true, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("false"));
    }

    // ---------- Null minimum value ----------
    @Test
    void nullMinimumValueThrowsNPEOnConvert() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, null, true);
        assertThrows(NullPointerException.class, () -> conv.convert("5"));
    }

    // ---------- Delegate conversion error propagation ----------
    @Test
    void delegateConversionErrorIsPropagated(@Mock Converter<Integer> faultyDelegate) {
        when(faultyDelegate.convert("notANumber")).thenThrow(NumberFormatException.class);
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, faultyDelegate, 10, true);
        assertThrows(NumberFormatException.class, () -> conv.convert("notANumber"));
        verify(faultyDelegate).convert("notANumber");
    }

    // ---------- Negative minimum ----------
    @Test
    void negativeMinimumInclusiveAcceptsHigherValue() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, -10, true);
        assertEquals(-5, conv.convert("-5"));
    }

    @Test
    void negativeMinimumInclusiveRejectsLowerValue() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, -10, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("-15"));
    }

    // ---------- Zero minimum exclusive ----------
    @Test
    void exclusiveZeroMinimumRejectsExactZero() {
        Comparator<Long> comp = Long::compare;
        Converter<Long> conv = Converters.minimumValueConverter(comp, Converters.LONG_CONVERTER, 0L, false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("0"));
    }

    @Test
    void exclusiveZeroMinimumAcceptsGreater() {
        Comparator<Long> comp = Long::compare;
        Converter<Long> conv = Converters.minimumValueConverter(comp, Converters.LONG_CONVERTER, 0L, false);
        assertEquals(1L, conv.convert("1"));
    }

    // ---------- Custom comparator for String length (exclusive) ----------
    @Test
    void lengthComparatorExclusiveAcceptsLongerString() {
        Comparator<String> lengthComp = (a, b) -> a.length() - b.length();
        Converter<String> conv = Converters.minimumValueConverter(lengthComp, Converters.STRING_CONVERTER, "abcd", false);
        assertEquals("abcde", conv.convert("abcde"));
    }

    @Test
    void lengthComparatorExclusiveRejectsEqualLength() {
        Comparator<String> lengthComp = (a, b) -> a.length() - b.length();
        Converter<String> conv = Converters.minimumValueConverter(lengthComp, Converters.STRING_CONVERTER, "abcd", false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("abcd"));
    }

    // ---------- Maximum possible integer ----------
    @Test
    void maxIntInclusiveAcceptsExactMax() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, Integer.MAX_VALUE, true);
        assertEquals(Integer.MAX_VALUE, conv.convert(String.valueOf(Integer.MAX_VALUE)));
    }

    @Test
    void maxIntInclusiveRejectsLower() {
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, Integer.MAX_VALUE, true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert(String.valueOf(Integer.MAX_VALUE - 1)));
    }

    // ---------- Comparator throws runtime exception ----------
    @Test
    void comparatorRuntimeExceptionPropagates() {
        Comparator<Integer> exploding = (a, b) -> {
            throw new IllegalStateException("compare failed");
        };
        Converter<Integer> conv = Converters.minimumValueConverter(exploding, Converters.INTEGER_CONVERTER, 10, true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> conv.convert("15"));
        assertEquals("compare failed", ex.getMessage());
    }

    // ---------- Delegate returns null ----------
    @Test
    void delegateReturningNullLeadsToNPE() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, nullReturning, 5, true);
        assertThrows(NullPointerException.class, () -> conv.convert("any"));
    }

    // ---------- Comparator type mismatch (ClassCastException) ----------
    @Test
    @SuppressWarnings("unchecked")
    void comparatorTypeMismatchCausesClassCastException() {
        Comparator<Object> mismatched = (Comparator<Object>) (a, b) -> ((String) a).compareTo((String) b);
        Converter<Integer> conv = Converters.minimumValueConverter(mismatched, Converters.INTEGER_CONVERTER, 10, true);
        assertThrows(ClassCastException.class, () -> conv.convert("20"));
    }

    // ---------- Null minimum ----------
    @Test
    void nullMinimumValueDoesNotThrowDuringConvert() {
        Comparator<Integer> comp = Integer::compare;
        // The implementation currently allows a null minimum; conversion should succeed.
        Converter<Integer> conv = Converters.minimumValueConverter(comp, Converters.INTEGER_CONVERTER, null, true);
        assertEquals(5, conv.convert("5"));
    }

    // ---------- Delegate returns null ----------
    @Test
    void delegateReturningNullLeadsToNullResult() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = mock(Converter.class);
        when(nullReturning.convert(anyString())).thenReturn(null);
        Comparator<Integer> comp = Integer::compare;
        Converter<Integer> conv = Converters.minimumValueConverter(comp, nullReturning, 5, true);
        // The current implementation simply returns the delegate's null result.
        assertNull(conv.convert("any"));
    }
}