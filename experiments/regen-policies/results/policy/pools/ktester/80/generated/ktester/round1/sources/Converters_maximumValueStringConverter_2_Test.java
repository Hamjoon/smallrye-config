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
import java.util.function.IntFunction;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_2_Test {

    /**
     * Custom type with comparator **
     */
    static final class MyNumber {

        private final int value;

        MyNumber(int value) {
            this.value = value;
        }

        int getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyNumber) && ((MyNumber) o).value == this.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "MyNumber(" + value + ")";
        }
    }

    /**
     * Verify that the converter created with an inclusive maximum accepts values
     * up to and including the limit and rejects values above it.
     */
    @Test
    void inclusiveMaximumInteger() {
        // Comparator for natural ordering of Integer
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // Delegate converter that turns a String into Integer
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Build the maximum‑value converter (inclusive = true, max = "10")
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
        // Values below the maximum are accepted
        assertEquals(5, maxConverter.convert("5"));
        // The maximum itself is accepted because the range is inclusive
        assertEquals(10, maxConverter.convert("10"));
        // Anything above the maximum must cause an exception
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    /**
     * Verify that the converter created with an exclusive maximum rejects the
     * limit itself.
     */
    @Test
    void exclusiveMaximumInteger() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // inclusive = false, so "10" is not allowed
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", false);
        assertEquals(5, maxConverter.convert("5"));
        // The limit should now be rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
    }

    /**
     * Use a non‑numeric type (String) with a custom comparator to ensure the
     * method works for arbitrary types.
     */
    @Test
    void inclusiveMaximumStringWithCustomComparator() {
        // Comparator that orders strings by their length
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        // The built‑in string converter simply returns the raw string
        Converter<String> delegate = Converters.STRING_CONVERTER;
        // Maximum length = 3 (the string "abc")
        Converter<String> maxConverter = Converters.maximumValueStringConverter(lengthComparator, delegate, "abc", true);
        // Shorter strings are accepted
        assertEquals("ab", maxConverter.convert("ab"));
        // Same length as the maximum is accepted because the range is inclusive
        assertEquals("abc", maxConverter.convert("abc"));
        // Longer strings must be rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("abcd"));
    }

    /**
     * Invalid maximum string – delegate conversion failure **
     */
    @Test
    void maximumStringInvalidInteger() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // The delegate will throw IllegalArgumentException for a non‑numeric string
        assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "notANumber", true));
    }

    /**
     * Null arguments handling **
     */
    @Test
    void nullComparatorThrowsNPE() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, delegate, "10", true));
    }

    @Test
    void nullDelegateThrowsNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, null, "10", true));
    }

    @Test
    void nullMaximumValueStringThrowsNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, null, true));
    }

    /**
     * Different type – Double converter with custom comparator **
     */
    @Test
    void exclusiveMaximumDouble() {
        Comparator<Double> comparator = (a, b) -> Double.compare(a, b);
        Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
        // exclusive = false, max = "5.5"
        Converter<Double> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "5.5", false);
        // value lower than max is accepted
        assertEquals(5.4, maxConverter.convert("5.4"));
        // value equal to max must be rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5.5"));
    }

    /**
     * Exceeding maximum (inclusive true) **
     */
    @Test
    void exceedingMaximumInclusive() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    /**
     * Whitespace in maximum string – integer converter trims **
     */
    @Test
    void maximumStringWithWhitespace() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // The integer converter trims, so " 10 " is interpreted as 10
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, " 10 ", true);
        assertEquals(10, maxConverter.convert("10"));
        assertEquals(9, maxConverter.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    /**
     * Descending comparator effect **
     */
    @Test
    void descendingComparatorMakesLowerValueInvalid() {
        // reverse order
        Comparator<Integer> descending = (a, b) -> b.compareTo(a);
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(descending, delegate, "10", true);
        // With reversed order, "5" is considered greater than the bound "10"
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5"));
        // "10" itself is still accepted because comparator returns 0
        assertEquals(10, maxConverter.convert("10"));
    }

    @Test
    void customTypeExclusiveMaximum() {
        Comparator<MyNumber> comparator = (a, b) -> Integer.compare(a.getValue(), b.getValue());
        // Simple converter that parses an integer and wraps it in MyNumber
        Converter<MyNumber> delegate = new Converter<>() {

            @Override
            public MyNumber convert(String value) {
                return new MyNumber(Integer.valueOf(value.trim()));
            }
        };
        // exclusive maximum = 20
        Converter<MyNumber> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "20", false);
        // value equal to bound must be rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("20"));
        // lower value is accepted
        MyNumber expected = new MyNumber(19);
        assertEquals(expected, maxConverter.convert("19"));
    }

    /**
     * Null value conversion (delegate does not accept null) **
     */
    @Test
    void convertNullThrowsNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
        assertThrows(NullPointerException.class, () -> maxConverter.convert(null));
    }

    /**
     * Comparator throws exception during comparison **
     */
    @Test
    void comparatorThrowsDuringComparison() {
        Comparator<Integer> exploding = (a, b) -> {
            throw new IllegalStateException("compare failed");
        };
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(exploding, delegate, "10", true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> maxConverter.convert("5"));
        assertEquals("compare failed", ex.getMessage());
    }

    /**
     * Comparator type mismatch causing ClassCastException **
     */
    @Test
    void comparatorTypeMismatchLeadsToClassCastException() {
        // Comparator expects Integer, but delegate returns String
        Comparator<Integer> comparator = (a, b) -> ((Integer) a).compareTo((Integer) b);
        Converter<String> delegate = Converters.STRING_CONVERTER;
        // The maximum value must be a String that can be cast to Integer – we use "10"
        // This will succeed in creating the converter because delegate converts "10" to "10"
        // The mismatch appears when the comparator is invoked.
        Converter<String> maxConverter = Converters.maximumValueStringConverter(// raw cast to satisfy generics
        (Comparator) comparator, delegate, "10", true);
        // Attempting to convert any value triggers the comparator and thus a ClassCastException
        assertThrows(ClassCastException.class, () -> maxConverter.convert("5"));
    }

    /**
     * Delegate returns null for maximum value leading to NPE on conversion **
     */
    @Test
    void delegateReturnsNullMaximumLeadsToNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // Converter that treats empty string as null
        Converter<Integer> delegate = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER, null);
        // maximumValue is empty string => delegate.convert("") returns null
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, delegate, "", true);
        // Any non‑null conversion will try to compare with a null bound and fail with NPE
        assertThrows(NullPointerException.class, () -> maxConverter.convert("5"));
    }

    /**
     * Maximum value string is whitespace only – delegate conversion failure **
     */
    @Test
    void whitespaceOnlyMaximumStringFailsDuringCreation() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // The integer converter will trim to empty string and then throw NumberFormatException
        assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "   ", true));
    }
}
