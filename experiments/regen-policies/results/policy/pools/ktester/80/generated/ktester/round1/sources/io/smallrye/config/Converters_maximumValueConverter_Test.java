package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueConverter_Test {

    /**
     * Simple comparable class used for custom tests.
     */
    static class SimpleComparable implements Comparable<SimpleComparable> {

        final int field;

        SimpleComparable(int field) {
            this.field = field;
        }

        @Override
        public int compareTo(SimpleComparable o) {
            return Integer.compare(this.field, o.field);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof SimpleComparable && ((SimpleComparable) obj).field == this.field;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(field);
        }

        @Override
        public String toString() {
            return "{\"field\":" + field + '}';
        }
    }

    /**
     * Converter that creates {@link SimpleComparable} from a numeric string.
     */
    static final class SimpleComparableConverter implements Converter<SimpleComparable> {

        @Override
        public SimpleComparable convert(String value) {
            return new SimpleComparable(Integer.parseInt(value.trim()));
        }
    }

    /**
     * Comparator that throws {@link ClassCastException} from {@code compareTo}.
     */
    static final class SimpleExceptionComparable extends SimpleComparable {

        SimpleExceptionComparable(int field) {
            super(field);
        }

        @Override
        public int compareTo(SimpleComparable o) {
            throw new ClassCastException("Intentional exception from compareTo");
        }
    }

    /**
     * Converter that creates {@link SimpleExceptionComparable}.
     */
    static final class SimpleExceptionComparableConverter implements Converter<SimpleExceptionComparable> {

        @Override
        public SimpleExceptionComparable convert(String value) {
            return new SimpleExceptionComparable(Integer.parseInt(value.trim()));
        }
    }

    /**
     * Converter that always returns {@code null}.
     */
    static final class NullReturningConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    private static Stream<Arguments> integerInclusiveTrueProvider() {
        return Stream.of(Arguments.of(Converters.INTEGER_CONVERTER, 10, "5", 5), Arguments.of(Converters.INTEGER_CONVERTER, 10, "10", 10), Arguments.of(Converters.INTEGER_CONVERTER, 10, "15", null));
    }

    private static Stream<Arguments> integerInclusiveFalseProvider() {
        return Stream.of(Arguments.of(Converters.INTEGER_CONVERTER, 20, "19", 19), Arguments.of(Converters.INTEGER_CONVERTER, 20, "20", null), Arguments.of(Converters.INTEGER_CONVERTER, 20, "30", null));
    }

    private static Stream<Arguments> integerEdgeCasesProvider() {
        return Stream.of(// max = 0, value = -1 (accepted)
        Arguments.of(Converters.INTEGER_CONVERTER, 0, true, "-1", -1), // max = -10, exclusive, value = -11 (accepted)
        Arguments.of(Converters.INTEGER_CONVERTER, -10, false, "-11", -11), // max = -10, exclusive, value = -10 (rejected)
        Arguments.of(Converters.INTEGER_CONVERTER, -10, false, "-10", null));
    }

    private static Stream<Arguments> integerExtremeValuesProvider() {
        return Stream.of(// Integer.MAX_VALUE inclusive
        Arguments.of(Integer.MAX_VALUE, true, "2147483647", Integer.MAX_VALUE), // Integer.MAX_VALUE exclusive – same value rejected
        Arguments.of(Integer.MAX_VALUE, false, "2147483647", null), // Integer.MIN_VALUE inclusive – exact min accepted
        Arguments.of(Integer.MIN_VALUE, true, "-2147483648", Integer.MIN_VALUE));
    }

    private static Stream<Arguments> integerWhitespaceProvider() {
        return Stream.of(// inclusive true, value with spaces below max
        Arguments.of(10, true, "  9  ", 9), // inclusive false, value with spaces equal to max – rejected
        Arguments.of(10, false, " 10 ", null));
    }

    private static Stream<Arguments> stringInclusiveTrueProvider() {
        return Stream.of(Arguments.of("m", true, "a", "a"), Arguments.of("m", true, "m", "m"), Arguments.of("m", true, "z", null));
    }

    private static Stream<Arguments> customComparableProvider() {
        return Stream.of(// inclusive true, lower value accepted
        Arguments.of(new SimpleComparable(5), true, "3", new SimpleComparable(3)), // inclusive false, equal value rejected
        Arguments.of(new SimpleComparable(5), false, "5", null));
    }

    private static Stream<Arguments> doubleNaNInclusiveTrueProvider() {
        return Stream.of(// both NaN – accepted
        Arguments.of(Double.NaN, true, "NaN", Double.NaN), // finite value vs NaN max – accepted (finite < NaN)
        Arguments.of(Double.NaN, true, "1.23", 1.23));
    }

    private static Stream<Arguments> doubleNaNInclusiveFalseProvider() {
        return Stream.of(// both NaN – exclusive => rejected
        Arguments.of(Double.NaN, false, "NaN", IllegalArgumentException.class), // finite value vs NaN max – accepted (finite < NaN)
        Arguments.of(Double.NaN, false, "0.0", 0.0));
    }

    private static Stream<Arguments> doubleNaNNonNaNProvider() {
        return Stream.of(// inclusive true
        Arguments.of(Double.NaN, true, "123.45", 123.45), // inclusive false
        Arguments.of(Double.NaN, false, "123.45", 123.45));
    }

    /**
     * Verify that values lower than the configured maximum are accepted.
     */
    @Test
    void lowerThanMaximumIsAccepted() {
        // delegate that converts a String to Integer
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // maximum = 10, inclusive = true
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, 10, true);
        assertEquals(5, maxConverter.convert("5"));
    }

    /**
     * Verify that a value equal to the maximum is accepted when the range is inclusive.
     */
    @Test
    void equalToMaximumInclusiveIsAccepted() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, 10, true);
        assertEquals(10, maxConverter.convert("10"));
    }

    /**
     * Verify that a value equal to the maximum is rejected when the range is exclusive.
     */
    @Test
    void equalToMaximumExclusiveIsRejected() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, 10, false);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
    }

    /**
     * Verify that a value greater than the maximum is always rejected.
     */
    @Test
    void greaterThanMaximumIsRejected() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, 10, true);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("15"));
    }

    /**
     * Verify that the converter works with a non‑Integer comparable type (e.g., String).
     */
    @Test
    void stringMaximumValueConverter() {
        // Use the built‑in String converter (which simply returns the input)
        Converter<String> delegate = Converters.STRING_CONVERTER;
        // maximum = "m", inclusive = true (lexicographic order)
        Converter<String> maxConverter = Converters.maximumValueConverter(delegate, "m", true);
        assertEquals("a", maxConverter.convert("a"));
        assertEquals("m", maxConverter.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("z"));
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("integerInclusiveTrueProvider")
    @DisplayName("Integer – inclusive true")
    void integerInclusiveTrue(Converter<Integer> delegate, Integer max, String valueToConvert, Integer expected) {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, max, true);
        assertEquals(expected, maxConverter.convert(valueToConvert));
    }

    @Test
    @DisplayName("Integer – inclusive true – greater than max throws")
    void integerInclusiveTrueGreaterThanThrows() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("15"));
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("integerInclusiveFalseProvider")
    @DisplayName("Integer – inclusive false")
    void integerInclusiveFalse(Converter<Integer> delegate, Integer max, String valueToConvert, Integer expected) {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, max, false);
        if (expected == null) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            assertEquals(expected, maxConverter.convert(valueToConvert));
        }
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("integerEdgeCasesProvider")
    @DisplayName("Integer – edge cases")
    void integerEdgeCases(Converter<Integer> delegate, Integer max, boolean inclusive, String valueToConvert, Integer expected) {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, max, inclusive);
        if (expected == null) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            assertEquals(expected, maxConverter.convert(valueToConvert));
        }
    }

    @ParameterizedTest(name = "[{index}] max={1}, inclusive={2}, value={3}")
    @MethodSource("integerExtremeValuesProvider")
    @DisplayName("Integer – extreme values")
    void integerExtremeValues(Integer max, boolean inclusive, String valueToConvert, Integer expected) {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, max, inclusive);
        if (expected == null) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            assertEquals(expected, maxConverter.convert(valueToConvert));
        }
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("integerWhitespaceProvider")
    @DisplayName("Integer – whitespace handling")
    void integerWhitespaceHandling(Integer max, boolean inclusive, String valueToConvert, Integer expected) {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, max, inclusive);
        if (expected == null) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            assertEquals(expected, maxConverter.convert(valueToConvert));
        }
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("stringInclusiveTrueProvider")
    @DisplayName("String – inclusive true")
    void stringInclusiveTrue(String max, boolean inclusive, String valueToConvert, String expected) {
        Converter<String> maxConverter = Converters.maximumValueConverter(Converters.STRING_CONVERTER, max, inclusive);
        if (expected == null) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            assertEquals(expected, maxConverter.convert(valueToConvert));
        }
    }

    @Test
    @DisplayName("Null delegate – NPE on conversion")
    void nullDelegateThrowsNPE() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(null, 5, true);
        assertThrows(NullPointerException.class, () -> maxConverter.convert("5"));
    }

    @Test
    @DisplayName("Null maximum value – NPE on conversion (Integer)")
    void nullMaximumValueIntegerThrowsNPE() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, null, true);
        assertThrows(NullPointerException.class, () -> maxConverter.convert("5"));
    }

    @Test
    @DisplayName("Null maximum value – NPE on conversion (String)")
    void nullMaximumValueStringThrowsNPE() {
        Converter<String> maxConverter = Converters.maximumValueConverter(Converters.STRING_CONVERTER, null, false);
        assertThrows(NullPointerException.class, () -> maxConverter.convert("any"));
    }

    @Test
    @DisplayName("Delegate conversion exception propagates (invalid boolean)")
    void delegateConversionExceptionPropagates() {
        Converter<Boolean> maxConverter = Converters.maximumValueConverter(Converters.BOOLEAN_CONVERTER, true, true);
        // BOOLEAN_CONVERTER throws IllegalArgumentException for unknown values
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("notABoolean"));
    }

    @Test
    @DisplayName("Delegate returns null – NPE during range check")
    void delegateReturnsNullThrowsNPE() {
        Converter<String> nullReturning = new NullReturningConverter<>();
        Converter<String> maxConverter = Converters.maximumValueConverter(nullReturning, "any", true);
        assertThrows(NullPointerException.class, () -> maxConverter.convert("something"));
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("customComparableProvider")
    @DisplayName("Custom Comparable – normal behaviour")
    void customComparableNormal(SimpleComparable max, boolean inclusive, String valueToConvert, SimpleComparable expected) {
        Converter<SimpleComparable> maxConverter = Converters.maximumValueConverter(new SimpleComparableConverter(), max, inclusive);
        if (expected == null) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            SimpleComparable result = maxConverter.convert(valueToConvert);
            assertNotNull(result);
            assertEquals(expected.field, result.field);
        }
    }

    @Test
    @DisplayName("Custom Comparable – comparator throws ClassCastException")
    void customComparableComparatorException() {
        SimpleComparable max = new SimpleComparable(5);
        Converter<SimpleComparable> maxConverter = Converters.maximumValueConverter(new SimpleExceptionComparableConverter(), max, true);
        // The compareTo implementation throws ClassCastException
        assertThrows(ClassCastException.class, () -> maxConverter.convert("3"));
    }

    @Test
    @DisplayName("Custom Comparable – comparator throws ClassCastException (exclusive)")
    void customComparableComparatorExceptionExclusive() {
        SimpleComparable max = new SimpleComparable(5);
        Converter<SimpleComparable> maxConverter = Converters.maximumValueConverter(new SimpleExceptionComparableConverter(), max, false);
        assertThrows(ClassCastException.class, () -> maxConverter.convert("5"));
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("doubleNaNInclusiveTrueProvider")
    @DisplayName("Double NaN – inclusive true")
    void doubleNaNInclusiveTrue(Double max, boolean inclusive, String valueToConvert, Double expected) {
        Converter<Double> maxConverter = Converters.maximumValueConverter(Converters.DOUBLE_CONVERTER, max, inclusive);
        Double result = maxConverter.convert(valueToConvert);
        if (expected.isNaN()) {
            assertTrue(result.isNaN(), "Result should be NaN");
        } else {
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("doubleNaNInclusiveFalseProvider")
    @DisplayName("Double NaN – inclusive false")
    void doubleNaNInclusiveFalse(Double max, boolean inclusive, String valueToConvert, Object expected) {
        Converter<Double> maxConverter = Converters.maximumValueConverter(Converters.DOUBLE_CONVERTER, max, inclusive);
        if (expected instanceof Class && ((Class<?>) expected).equals(IllegalArgumentException.class)) {
            assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(valueToConvert));
        } else {
            Double result = maxConverter.convert(valueToConvert);
            if (expected instanceof Double && ((Double) expected).isNaN()) {
                assertTrue(result.isNaN(), "Result should be NaN");
            } else {
                assertEquals(expected, result);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] value={2}, max={1}, inclusive={3}")
    @MethodSource("doubleNaNNonNaNProvider")
    @DisplayName("Double NaN as maximum with non‑NaN value")
    void doubleNaNWithNonNaNValue(Double max, boolean inclusive, String valueToConvert, Double expected) {
        Converter<Double> maxConverter = Converters.maximumValueConverter(Converters.DOUBLE_CONVERTER, max, inclusive);
        Double result = maxConverter.convert(valueToConvert);
        assertEquals(expected, result);
    }
}
