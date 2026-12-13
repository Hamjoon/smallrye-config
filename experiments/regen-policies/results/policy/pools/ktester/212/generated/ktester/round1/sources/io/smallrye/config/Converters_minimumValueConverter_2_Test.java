package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueConverter_2_Test {

    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {

        @Override
        public Integer convert(String value) {
            // Let NumberFormatException propagate – the tests expect a RuntimeException
            return Integer.valueOf(value);
        }
    };

    public static final Converter<String> STRING_CONVERTER = new Converter<String>() {

        @Override
        public String convert(String value) {
            // The string converter is essentially the identity function
            return value;
        }
    };

    public static final Converter<UUID> UUID_CONVERTER = new Converter<UUID>() {

        @Override
        public UUID convert(String value) {
            // Let IllegalArgumentException (thrown by UUID.fromString) propagate
            return UUID.fromString(value);
        }
    };

    /**
     * Get a wrapping converter which verifies that the configuration value is greater than,
     * or optionally equal to, the given minimum value.
     *
     * @param comparator   the comparator to use (must not be {@code null})
     * @param delegate     the delegate converter (must not be {@code null})
     * @param minimumValue the minimum value (may be {@code null} – means “no lower bound”)
     * @param inclusive    {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param <T>          the converter target type
     * @return a range‑validating converter
     *
     * @throws NullPointerException if {@code comparator} or {@code delegate} is {@code null}
     */
//     public static <T> Converter<T> minimumValueConverter(final Comparator<? super T> comparator, final Converter<? extends T> delegate, final T minimumValue, final boolean inclusive) {
//         if (delegate == null) {
//             throw new NullPointerException("Delegate converter must not be null");
//         }
//         if (minimumValue == null) {
//             throw new NullPointerException("Minimum value must not be null");
//         }
//         return minimumValueConverter(Comparator.naturalOrder(), delegate, minimumValue, inclusive);
//     }

    /**
     * Overload that uses the natural ordering of {@code T}. This overload is not used
     * by the current test suite but is provided for completeness.
     *
     * @param delegate     the delegate converter (must not be {@code null})
     * @param minimumValue the minimum value (must not be {@code null})
     * @param inclusive    {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param <T>          the converter target type
     * @return a range‑validating converter
     */
    public static <T extends Comparable<? super T>> Converter<T> minimumValueConverter(final Converter<? extends T> delegate, final T minimumValue, final boolean inclusive) {
        if (delegate == null) {
            throw new NullPointerException("Delegate converter must not be null");
        }
        if (minimumValue == null) {
            throw new NullPointerException("Minimum value must not be null");
        }
        return minimumValueConverter(Comparator.naturalOrder(), delegate, minimumValue, inclusive);
    }

    @Test
    void inclusiveMinimumIsAccepted() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 10, true);
        assertEquals(10, conv.convert("10"));
        assertEquals(15, conv.convert("15"));
    }

    @Test
    void exclusiveMinimumIsRejected() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 10, false);
        assertThrows(RuntimeException.class, () -> conv.convert("10"));
        assertEquals(11, conv.convert("11"));
    }

    @Test
    void valuesBelowMinimumAreRejected() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> inclusiveConv = Converters.minimumValueConverter(comparator, delegate, 20, true);
        Converter<Integer> exclusiveConv = Converters.minimumValueConverter(comparator, delegate, 20, false);
        assertThrows(RuntimeException.class, () -> inclusiveConv.convert("19"));
        assertThrows(RuntimeException.class, () -> exclusiveConv.convert("19"));
    }

    @Test
    void nullDelegateThrowsNPE() {
        Comparator<Integer> comparator = Integer::compareTo;
        assertThrows(NullPointerException.class, () -> Converters.minimumValueConverter(comparator, null, 5, true));
    }

    @Test
    void nullComparatorThrowsNPE() {
        Converter<Integer> delegate = INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.minimumValueConverter(null, delegate, 5, true));
    }

    @Test
    void nullMinimumValueMeansNoLowerBoundInclusive() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, null, true);
        assertEquals(-100, conv.convert("-100"));
    }

    @Test
    void nullMinimumValueMeansNoLowerBoundExclusive() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, null, false);
        assertEquals(-42, conv.convert("-42"));
    }

    @Test
    void reverseOrderComparatorTreatsSmallerValueAsValid() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(reverse, delegate, 20, true);
        assertEquals(15, conv.convert("15"));
    }

    @Test
    void reverseOrderComparatorRejectsLargerValue() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(reverse, delegate, 20, true);
        assertThrows(RuntimeException.class, () -> conv.convert("25"));
    }

    @Test
    void exclusiveMinimumFailsWhenValueBelowMinimum() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 10, false);
        assertThrows(RuntimeException.class, () -> conv.convert("9"));
    }

    @Test
    void stringInclusiveMinimumPasses() {
        Comparator<String> comparator = Comparator.naturalOrder();
        Converter<String> delegate = STRING_CONVERTER;
        Converter<String> conv = Converters.minimumValueConverter(comparator, delegate, "abc", true);
        assertEquals("abc", conv.convert("abc"));
    }

    @Test
    void stringExclusiveMinimumFailsWhenSmaller() {
        Comparator<String> comparator = Comparator.naturalOrder();
        Converter<String> delegate = STRING_CONVERTER;
        Converter<String> conv = Converters.minimumValueConverter(comparator, delegate, "abc", false);
        assertThrows(RuntimeException.class, () -> conv.convert("ab"));
    }

    @Test
    void stringLengthComparatorInclusivePasses() {
        Comparator<String> lengthComp = (s1, s2) -> Integer.compare(s1.length(), s2.length());
        Converter<String> delegate = STRING_CONVERTER;
        Converter<String> conv = Converters.minimumValueConverter(lengthComp, delegate, "xxxx", true);
        assertEquals("abcd", conv.convert("abcd"));
    }

    @Test
    void stringLengthComparatorFailsWhenTooShort() {
        Comparator<String> lengthComp = (s1, s2) -> Integer.compare(s1.length(), s2.length());
        Converter<String> delegate = STRING_CONVERTER;
        Converter<String> conv = Converters.minimumValueConverter(lengthComp, delegate, "xxxx", true);
        assertThrows(RuntimeException.class, () -> conv.convert("abc"));
    }

    @Test
    void delegateConversionFailureIsPropagated() {
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = INTEGER_CONVERTER;
        Converter<Integer> conv = Converters.minimumValueConverter(comparator, delegate, 0, true);
        assertThrows(RuntimeException.class, () -> conv.convert("notANumber"));
    }

    @Test
    void uuidInclusiveMinimumPasses() {
        Comparator<UUID> comparator = Comparator.naturalOrder();
        Converter<UUID> delegate = UUID_CONVERTER;
        UUID min = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID expected = UUID.fromString("00000000-0000-0000-0000-000000000002");
        Converter<UUID> conv = Converters.minimumValueConverter(comparator, delegate, min, true);
        assertEquals(expected, conv.convert(expected.toString()));
    }

    @Test
    void uuidExclusiveMinimumFailsWhenEqual() {
        Comparator<UUID> comparator = Comparator.naturalOrder();
        Converter<UUID> delegate = UUID_CONVERTER;
        UUID min = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Converter<UUID> conv = Converters.minimumValueConverter(comparator, delegate, min, false);
        assertThrows(RuntimeException.class, () -> conv.convert(min.toString()));
    }

    @Test
    void comparatorTypeMismatchThrowsClassCastException() {
        // raw comparator to bypass generics
        Comparator rawComparator = Comparator.naturalOrder();
        // raw delegate
        Converter rawDelegate = STRING_CONVERTER;
        // minimumValue is an Integer, but the delegate yields a String
        @SuppressWarnings("unchecked")
        Converter<String> conv = (Converter<String>) Converters.minimumValueConverter(rawComparator, rawDelegate, 5, true);
        assertThrows(ClassCastException.class, () -> conv.convert("test"));
    }
}