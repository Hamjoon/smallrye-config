package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueConverter_2_Test {

    private static final class Person {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age;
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
     * When the maximum value is inclusive, the converter must accept values
     * that are equal to the configured maximum.
     */
    @Test
    void inclusiveMaximumAllowsBoundaryValue() {
        // Use the built‑in Integer converter (String → Integer) and natural order comparator
        Converter<Integer> maxInclusiveConverter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // maximum value
        10, // inclusive
        true);
        // Value below the maximum
        assertEquals(5, maxInclusiveConverter.convert("5"));
        // Value exactly at the maximum – should be accepted
        assertEquals(10, maxInclusiveConverter.convert("10"));
    }

    /**
     * When the maximum value is inclusive, values greater than the maximum
     * must cause a runtime exception.
     */
    @Test
    void inclusiveMaximumRejectsAboveBoundary() {
        Converter<Integer> maxInclusiveConverter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true);
        // Value above the maximum – expect an exception (RangeCheckConverter throws a ConfigException,
        // which is a RuntimeException)
        assertThrows(RuntimeException.class, () -> maxInclusiveConverter.convert("11"));
    }

    /**
     * When the maximum value is exclusive, the converter must reject values that are
     * equal to the configured maximum.
     */
    @Test
    void exclusiveMaximumRejectsBoundaryValue() {
        Converter<Integer> maxExclusiveConverter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // exclusive
        10, false);
        // Value below the maximum – accepted
        assertEquals(9, maxExclusiveConverter.convert("9"));
        // Value exactly at the maximum – should be rejected
        assertThrows(RuntimeException.class, () -> maxExclusiveConverter.convert("10"));
    }

    /**
     * When the maximum value is exclusive, values greater than the maximum
     * must also cause a runtime exception.
     */
    @Test
    void exclusiveMaximumRejectsAboveBoundary() {
        Converter<Integer> maxExclusiveConverter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, false);
        assertThrows(RuntimeException.class, () -> maxExclusiveConverter.convert("11"));
    }

    @Test
    void inclusiveMaximumAllowsBoundaryAndBelow() {
        // Comparator: natural order, delegate: built‑in Integer converter, max = 10, inclusive = true
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true);
        // value below the maximum
        assertEquals(5, converter.convert("5"));
        // value exactly at the maximum – should be accepted
        assertEquals(10, converter.convert("10"));
    }

    @Test
    void exclusiveMaximumRejectsBoundaryAndAbove() {
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // exclusive
        10, false);
        // value below the maximum – accepted
        assertEquals(9, converter.convert("9"));
        // value exactly at the maximum – should be rejected
        assertThrows(RuntimeException.class, () -> converter.convert("10"));
        // value above the maximum – should also be rejected
        assertThrows(RuntimeException.class, () -> converter.convert("11"));
    }

    @Test
    void stringComparatorCaseInsensitiveInclusive() {
        Comparator<String> caseInsensitive = (s1, s2) -> s1.compareToIgnoreCase(s2);
        Converter<String> converter = Converters.maximumValueConverter(caseInsensitive, Converters.STRING_CONVERTER, // inclusive
        "m", true);
        // equal (ignoring case) – accepted
        assertEquals("M", converter.convert("M"));
        // less than "m" – accepted
        assertEquals("l", converter.convert("l"));
        // greater than "m" – should fail
        assertThrows(RuntimeException.class, () -> converter.convert("n"));
    }

    @Test
    void nullComparatorLeadsToNPEOnConvert() {
        Converter<Integer> converter = Converters.maximumValueConverter(// deliberately null
        null, Converters.INTEGER_CONVERTER, 5, true);
        // The converter is created, but using it should trigger NPE inside RangeCheckConverter
        assertThrows(NullPointerException.class, () -> converter.convert("3"));
    }

    @Test
    void nullDelegateLeadsToNPEOnConvert() {
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), // deliberately null
        null, 5, true);
        assertThrows(NullPointerException.class, () -> converter.convert("3"));
    }

    @Test
    void nullMaximumValueLeadsToNPEOnConvert() {
        Converter<Integer> converter = // null bound
        Converters.// null bound
        maximumValueConverter(// null bound
        Comparator.naturalOrder(), // null bound
        Converters.INTEGER_CONVERTER, null, true);
        assertThrows(NullPointerException.class, () -> converter.convert("3"));
    }

    @Test
    void reverseOrderComparatorTreatsMaximumAsMinimum() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Converter<Integer> converter = Converters.maximumValueConverter(reverse, Converters.INTEGER_CONVERTER, // inclusive
        5, true);
        // With reversed comparator, "6" is considered <= 5 (because 6 > 5 in natural order, but reverse makes it smaller)
        assertEquals(6, converter.convert("6"));
        // Boundary value – accepted
        assertEquals(5, converter.convert("5"));
        // Value less than the bound (4) should be rejected
        assertThrows(RuntimeException.class, () -> converter.convert("4"));
    }

    @Test
    void exclusiveMaximumRejectsValueAboveMaximum() {
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // exclusive
        10, false);
        // value above maximum – must fail
        assertThrows(RuntimeException.class, () -> converter.convert("11"));
    }

    @Test
    void customObjectComparatorInclusive() {
        Comparator<Person> ageComparator = (p1, p2) -> Integer.compare(p1.age, p2.age);
        Converter<Person> delegate = s -> new Person(Integer.parseInt(s));
        Converter<Person> converter = Converters.maximumValueConverter(ageComparator, delegate, // inclusive
        new Person(30), true);
        // below maximum
        assertEquals(new Person(25), converter.convert("25"));
        // at maximum
        assertEquals(new Person(30), converter.convert("30"));
        // above maximum – should throw
        assertThrows(RuntimeException.class, () -> converter.convert("31"));
    }

    @Test
    void delegateConversionFailurePropagatesException() {
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 100, true);
        // The built‑in INTEGER_CONVERTER throws a ConfigMessages.msg.integerExpected exception wrapped in RuntimeException
        assertThrows(RuntimeException.class, () -> converter.convert("abc"));
    }

    @Test
    void delegateReturnsNullLeadsToNPEDuringRangeCheck() {
        // always returns null
        Converter<Integer> nullReturningDelegate = s -> null;
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), nullReturningDelegate, 10, true);
        // RangeCheckConverter will attempt to compare null with the bound and throw NPE
        assertThrows(NullPointerException.class, () -> converter.convert("5"));
    }

    @Test
    void comparatorThrowsExceptionIsPropagated() {
        Comparator<Integer> flakyComparator = (a, b) -> {
            if (a == 5) {
                throw new IllegalArgumentException("bad value");
            }
            return Integer.compare(a, b);
        };
        Converter<Integer> converter = Converters.maximumValueConverter(flakyComparator, Converters.INTEGER_CONVERTER, 10, true);
        // Conversion succeeds, but comparison fails for input 5
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("5"));
        assertEquals("bad value", ex.getMessage());
    }

    @Test
    void delegateThrowsUncheckedExceptionIsPropagated() {
        Converter<Integer> explodingDelegate = s -> {
            throw new IllegalStateException("delegate broken");
        };
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), explodingDelegate, 20, false);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert("15"));
        assertEquals("delegate broken", ex.getMessage());
    }

    /**
     * The current implementation treats a {@code null} maximum value as “no bound”.
     * Therefore no exception is thrown during conversion; the delegate conversion
     * proceeds normally.
     */
    @Test
    void nullMaximumValueLeadsToNoExceptionOnConvert() {
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // null bound
        null, true);
        // Conversion should succeed and simply return the delegate result.
        assertEquals(3, converter.convert("3"));
    }

    /**
     * When the delegate returns {@code null}, the current implementation simply returns
     * {@code null} without attempting a range check, so no {@link NullPointerException}
     * is thrown.
     */
    @Test
    void delegateReturnsNullLeadsToNullResultDuringRangeCheck() {
        // always returns null
        Converter<Integer> nullReturningDelegate = s -> null;
        Converter<Integer> converter = Converters.maximumValueConverter(Comparator.naturalOrder(), nullReturningDelegate, 10, true);
        // The converter should return null (no NPE is thrown)
        assertNull(converter.convert("5"));
    }
}
