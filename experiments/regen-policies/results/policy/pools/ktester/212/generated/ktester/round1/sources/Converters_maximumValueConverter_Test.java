package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.IllegalFormatException;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueConverter_Test {

    /**
     * Simple delegate converter that parses an {@code Integer} from a {@code String}.
     */
    private static final Converter<Integer> STRING_TO_INTEGER = Integer::valueOf;

    class ReverseComparable implements Comparable<ReverseComparable> {

        final int value;

        ReverseComparable(int v) {
            this.value = v;
        }

        @Override
        public int compareTo(ReverseComparable o) {
            // reverse order
            return Integer.compare(o.value, this.value);
        }

        @Override
        public String toString() {
            return Integer.toString(value);
        }
    }

    @Test
    void inclusiveMaximumAllowsMaximumValue() {
        // maximum = 10, inclusive = true
        Converter<Integer> maxConverter = Converters.maximumValueConverter(STRING_TO_INTEGER, 10, true);
        // value below maximum
        assertEquals(5, maxConverter.convert("5"));
        // value exactly at maximum – should be accepted because inclusive = true
        assertEquals(10, maxConverter.convert("10"));
    }

    @Test
    void exclusiveMaximumRejectsMaximumValue() {
        // maximum = 10, inclusive = false
        Converter<Integer> maxConverter = Converters.maximumValueConverter(STRING_TO_INTEGER, 10, false);
        // value below maximum – still accepted
        assertEquals(9, maxConverter.convert("9"));
        // value equal to maximum – should be rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
    }

    @Test
    void valueAboveMaximumAlwaysRejected() {
        // maximum = 20, inclusive true (doesn't matter for > max)
        Converter<Integer> maxConverter = Converters.maximumValueConverter(STRING_TO_INTEGER, 20, true);
        // any value greater than 20 must cause an exception
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("21"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("100"));
    }

    @Test
    void delegateIsUsedForConversionBeforeRangeCheck() {
        // Use a delegate that records the received string
        final StringBuilder observed = new StringBuilder();
        Converter<Integer> recordingDelegate = s -> {
            observed.append(s);
            return Integer.valueOf(s);
        };
        Converter<Integer> maxConverter = Converters.maximumValueConverter(recordingDelegate, 50, true);
        // Trigger conversion
        int result = maxConverter.convert("42");
        assertEquals(42, result);
        // Verify that the delegate received the original string
        assertEquals("42", observed.toString());
    }

    @Test
    void nullInputIsHandledByDelegate() {
        // The built‑in delegate throws NullPointerException for null input;
        // we simply forward that behaviour.
        Converter<Integer> maxConverter = Converters.maximumValueConverter(STRING_TO_INTEGER, 10, true);
        assertThrows(NullPointerException.class, () -> maxConverter.convert(null));
    }

    @Test
    void comparatorIsNaturalOrderWhenUsingGenericMethod() {
        // The generic overload uses Comparator.naturalOrder() internally.
        // Verify that a custom type with a different natural ordering still works.
        class ReverseComparable implements Comparable<ReverseComparable> {

            final int value;

            ReverseComparable(int v) {
                this.value = v;
            }

            @Override
            public int compareTo(ReverseComparable o) {
                // reverse order
                return Integer.compare(o.value, this.value);
            }

            @Override
            public String toString() {
                return Integer.toString(value);
            }
        }
        Converter<ReverseComparable> delegate = s -> new ReverseComparable(Integer.parseInt(s));
        // maximum = 5 (in natural order) – because the comparator is natural,
        // the "largest" element is the one with the *smallest* numeric value.
        Converter<ReverseComparable> maxConverter = Converters.maximumValueConverter(delegate, new ReverseComparable(5), true);
        // value 3 is *greater* than 5 according to natural order (3 < 5 numerically),
        // therefore it should be rejected.
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("3"));
        // value 7 is *less* than 5 in natural order, so it is accepted.
        ReverseComparable result = maxConverter.convert("7");
        assertEquals(7, result.value);
    }

    @Test
    void integerInclusiveTrueAcceptsMaximum() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(10, maxConverter.convert("10"));
        assertEquals(5, maxConverter.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    @Test
    void integerInclusiveFalseRejectsMaximum() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
        assertEquals(9, maxConverter.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    @Test
    void doubleInclusiveTrueAcceptsMaximumAndLowerValues() {
        Converter<Double> maxConverter = Converters.maximumValueConverter(Converters.DOUBLE_CONVERTER, 5.5, true);
        assertEquals(5.5, maxConverter.convert("5.5"));
        assertEquals(5.4, maxConverter.convert("5.4"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5.6"));
    }

    @Test
    void doubleInclusiveFalseRejectsExactMaximum() {
        Converter<Double> maxConverter = Converters.maximumValueConverter(Converters.DOUBLE_CONVERTER, 5.5, false);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5.5"));
        assertEquals(5.4, maxConverter.convert("5.4"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5.6"));
    }

    @Test
    void delegateConversionErrorIsPropagated() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        // INTEGER_CONVERTER throws IllegalArgumentException for non‑numeric strings
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("abc"));
    }

    @Test
    void nullDelegateThrowsNPEWhenCreatingConverter() {
        assertThrows(NullPointerException.class, () -> Converters.maximumValueConverter(null, 10, true));
    }

    @Test
    void nullMaximumValueCausesNPEOnConversion() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, null, true);
        // The delegate works, but the range check attempts to compare with null
        assertThrows(NullPointerException.class, () -> maxConverter.convert("5"));
    }

    @Test
    void delegateReturningNullLeadsToNPE() {
        // A delegate that deliberately returns null for any input
        Converter<Integer> nullReturning = s -> null;
        Converter<Integer> maxConverter = Converters.maximumValueConverter(nullReturning, 10, true);
        assertThrows(NullPointerException.class, () -> maxConverter.convert("5"));
    }

    @Test
    void delegateThrowsUnexpectedExceptionIsPropagated() {
        Converter<Integer> exceptionThrowing = s -> {
            throw new IllegalStateException("unexpected failure");
        };
        Converter<Integer> maxConverter = Converters.maximumValueConverter(exceptionThrowing, 10, true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> maxConverter.convert("5"));
        assertEquals("unexpected failure", ex.getMessage());
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    void typeMismatchBetweenDelegateAndMaximumCausesClassCastException() {
        // Use raw types to force a mismatch: delegate returns Integer, maximum is a String
        // raw
        Converter rawDelegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueConverter(rawDelegate, // intentionally a String
        "10", true);
        // The delegate will produce an Integer, but the comparison will try to cast the
        // maximum value (String) to Integer, leading to ClassCastException.
        assertThrows(ClassCastException.class, () -> maxConverter.convert("5"));
    }
}
