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
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueConverter_2_Test {

    private static Stream<Arguments> integerNaturalInclusiveLowerUpperExclusiveProvider() {
        return Stream.of(// lower bound inclusive – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 20, false, "10", 10, null), // value strictly inside – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 20, false, "15", 15, null), // upper bound exclusive – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 20, false, "20", null, IllegalArgumentException.class), // below lower bound – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 20, false, "9", null, IllegalArgumentException.class), // above upper bound – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 20, false, "21", null, IllegalArgumentException.class));
    }

    private static Stream<Arguments> integerExclusiveLowerInclusiveUpperProvider() {
        return Stream.of(// lower bound exclusive – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, false, 20, true, "10", null, IllegalArgumentException.class), // upper bound inclusive – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, false, 20, true, "20", 20, null), // value strictly inside – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, false, 20, true, "15", 15, null));
    }

    private static Stream<Arguments> integerBothInclusiveProvider() {
        return Stream.of(Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 5, true, 15, true, "5", 5, null), Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 5, true, 15, true, "15", 15, null), Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 5, true, 15, true, "10", 10, null));
    }

    private static Stream<Arguments> integerBothExclusiveProvider() {
        return Stream.of(// lower bound exclusive – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 0, false, 10, false, "0", null, IllegalArgumentException.class), // upper bound exclusive – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 0, false, 10, false, "10", null, IllegalArgumentException.class), // strictly inside – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 0, false, 10, false, "5", 5, null));
    }

    private static Stream<Arguments> stringRangeProvider() {
        return Stream.of(// lower bound inclusive – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.STRING_CONVERTER, "apple", true, "banana", false, "apple", "apple", null), // upper bound exclusive – rejected
        Arguments.of(Comparator.naturalOrder(), Converters.STRING_CONVERTER, "apple", true, "banana", false, "banana", null, IllegalArgumentException.class), // value inside – accepted
        Arguments.of(Comparator.naturalOrder(), Converters.STRING_CONVERTER, "apple", true, "banana", false, "apricot", "apricot", null));
    }

    private static Stream<Arguments> doubleReverseOrderProvider() {
        return Stream.of(// lower (actually higher) bound inclusive – accepted
        Arguments.of(Collections.reverseOrder(), Converters.DOUBLE_CONVERTER, 5.0, true, 1.0, false, "5.0", 5.0, null), // upper (actually lower) bound exclusive – rejected
        Arguments.of(Collections.reverseOrder(), Converters.DOUBLE_CONVERTER, 5.0, true, 1.0, false, "1.0", null, IllegalArgumentException.class), // value between bounds – accepted
        Arguments.of(Collections.reverseOrder(), Converters.DOUBLE_CONVERTER, 5.0, true, 1.0, false, "3.0", 3.0, null));
    }

    private static Stream<Arguments> nullLowerBoundProvider() {
        return Stream.of(// No lower bound – any negative value accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, null, true, 100, false, "-999", -999, null), // Upper bound exclusive still enforced
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, null, true, 100, false, "100", null, IllegalArgumentException.class));
    }

    private static Stream<Arguments> nullUpperBoundProvider() {
        return Stream.of(// No upper bound – large value accepted
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 0, false, null, true, "1000", 1000, null), // Lower bound exclusive still enforced
        Arguments.of(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 0, false, null, true, "0", null, IllegalArgumentException.class));
    }

    /**
     * Verify that a value inside the inclusive range is accepted.
     */
    @Test
    void inclusiveRangeAcceptsValue() {
        Converter<Integer> converter = Converters.rangeValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // minimum
        10, // min inclusive
        true, // maximum
        20, // max inclusive
        true);
        assertEquals(15, converter.convert("15"));
    }

    /**
     * Verify that a value equal to the minimum is rejected when the lower bound is exclusive.
     */
    @Test
    void exclusiveMinimumRejectsBoundary() {
        Converter<Integer> converter = Converters.rangeValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // minimum
        10, // min exclusive
        false, // maximum
        20, // max inclusive
        true);
        assertThrows(RuntimeException.class, () -> converter.convert("10"));
    }

    /**
     * Verify that a value equal to the maximum is rejected when the upper bound is exclusive.
     */
    @Test
    void exclusiveMaximumRejectsBoundary() {
        Converter<Integer> converter = Converters.rangeValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // minimum
        10, // min inclusive
        true, // maximum
        20, // max exclusive
        false);
        assertThrows(RuntimeException.class, () -> converter.convert("20"));
    }

    /**
     * When both bounds are {@code null} the converter should behave like the delegate
     * (i.e. no range checking is performed).
     */
    @Test
    void nullBoundsDelegateOnly() {
        Converter<Integer> converter = Converters.rangeValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, // no minimum
        null, true, // no maximum
        null, true);
        assertEquals(5, converter.convert("5"));
    }

    /**
     * Verify that a value below the minimum (inclusive) is rejected.
     */
    @Test
    void belowMinimumIsRejected() {
        Converter<Integer> converter = Converters.rangeValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 30, true);
        assertThrows(RuntimeException.class, () -> converter.convert("9"));
    }

    /**
     * Verify that a value above the maximum (inclusive) is rejected.
     */
    @Test
    void aboveMaximumIsRejected() {
        Converter<Integer> converter = Converters.rangeValueConverter(Comparator.naturalOrder(), Converters.INTEGER_CONVERTER, 10, true, 30, true);
        assertThrows(RuntimeException.class, () -> converter.convert("31"));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("integerNaturalInclusiveUpperExclusiveProvider")
    void integerRange_Natural_InclusiveLower_ExclusiveUpper(Comparator<Integer> comparator, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Integer expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Integer> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("integerExclusiveLowerInclusiveUpperProvider")
    void integerRange_ExclusiveLower_InclusiveUpper(Comparator<Integer> comparator, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Integer expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Integer> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("integerBothInclusiveProvider")
    void integerRange_BothInclusive(Comparator<Integer> comparator, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Integer expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Integer> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("integerBothExclusiveProvider")
    void integerRange_BothExclusive(Comparator<Integer> comparator, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Integer expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Integer> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("stringRangeProvider")
    void stringRange_Natural_InclusiveLower_ExclusiveUpper(Comparator<String> comparator, Converter<String> delegate, String min, boolean minInc, String max, boolean maxInc, String input, String expectedValue, Class<? extends Throwable> expectedException) {
        Converter<String> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("doubleReverseOrderProvider")
    void doubleRange_ReverseOrder(Comparator<Double> comparator, Converter<Double> delegate, Double min, boolean minInc, Double max, boolean maxInc, String input, Double expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Double> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("nullLowerBoundProvider")
    void range_NullLowerBound(Comparator<Integer> comparator, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Integer expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Integer> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={6}")
    @MethodSource("nullUpperBoundProvider")
    void range_NullUpperBound(Comparator<Integer> comparator, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String input, Integer expectedValue, Class<? extends Throwable> expectedException) {
        Converter<Integer> converter = Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.convert(input));
        } else {
            assertEquals(expectedValue, converter.convert(input));
        }
    }

    // -----------------------------------------------------------------
    @Test
    void nullComparatorThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(null, Converters.INTEGER_CONVERTER, 0, true, 10, true));
    }
}
