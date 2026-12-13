package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.function.IntFunction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_2_Test {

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
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, min, // min inclusive
        true, max, // max inclusive
        true);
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
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueStringConverter(comparator, delegate, min, // exclusive minimum
        false, max, // inclusive maximum
        true);
        // then
        assertThrows(IllegalArgumentException.class, () -> exclusiveMinConverter.convert("10"));
        assertEquals(11, exclusiveMinConverter.convert("11"));
        // given – inclusive minimum, exclusive maximum
        Converter<Integer> exclusiveMaxConverter = Converters.rangeValueStringConverter(comparator, delegate, min, // inclusive minimum
        true, max, // exclusive maximum
        false);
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
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(comparator, faultyDelegate, // minimum value that fails conversion
        "notANumber", true, "20", true));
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
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(comparator, faultyDelegate, "10", true, // maximum value that fails conversion
        "bad", true));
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
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(comparator, delegate, // minimumValue is null
        null, true, "10", true));
    }

    /**
     * Verify that passing {@code null} as the maximum string results in a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenMaximumStringIsNull() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(comparator, delegate, "5", true, // maximumValue is null
        null, true));
    }

    /**
     * Verify that an ill‑formed range where {@code min > max} is rejected.
     */
    @Test
    void shouldRejectLogicalRangeErrorWhenMinGreaterThanMax() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(comparator, delegate, // min > max
        "30", true, "20", true));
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
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(comparator, delegate, // whitespace around bounds
        " 5 ", true, " 15 ", true);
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
        Converter<Person> rangeConverter = Converters.rangeValueStringConverter(personComparator, personConverter, "18", true, "65", // exclusive upper bound
        false);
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
        Converter<String> rangeConverter = Converters.rangeValueStringConverter(reverse, identity, // lower bound (in natural order)
        "b", // exclusive
        false, // upper bound
        "d", // inclusive
        true);
        // In reverse order, acceptable values are: "c" (between "d" and "b") and "d" (inclusive)
        assertEquals("c", rangeConverter.convert("c"));
        assertEquals("d", rangeConverter.convert("d"));
        // "b" is excluded (exclusive lower bound)
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("b"));
        // "e" is greater than "d" in natural order, thus less than "d" in reverse order -> rejected
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("e"));
    }
}
