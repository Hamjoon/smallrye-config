package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converters_minimumValueStringConverter_Test {

    private static Stream<Arguments> integerCases() {
        return Stream.of(// inclusive minimum = 10
        Arguments.of(Converters.INTEGER_CONVERTER, "10", true, "15", "15"), Arguments.of(Converters.INTEGER_CONVERTER, "10", true, "10", "10"), Arguments.of(Converters.INTEGER_CONVERTER, "10", true, "9", "IllegalArgumentException"), // exclusive minimum = 10
        Arguments.of(Converters.INTEGER_CONVERTER, "10", false, "11", "11"), Arguments.of(Converters.INTEGER_CONVERTER, "10", false, "10", "IllegalArgumentException"));
    }

    private static Stream<Arguments> stringCases() {
        return Stream.of(// inclusive minimum = "a"
        Arguments.of(Converters.STRING_CONVERTER, "a", true, "b", "b"), Arguments.of(Converters.STRING_CONVERTER, "a", true, "a", "a"), Arguments.of(Converters.STRING_CONVERTER, "a", true, "0", "IllegalArgumentException"));
    }

    /**
     * Verify that the returned converter enforces the minimum value when {@code inclusive}
     * is {@code true}. The minimum value itself must be accepted.
     */
    @Test
    void inclusiveMinimumIsAccepted_andBelowIsRejected() {
        // use the built‑in integer converter as the delegate
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // the minimum value is "10" and it is inclusive
        Converter<Integer> minConv = Converters.minimumValueStringConverter(delegate, "10", true);
        // values equal to or greater than 10 must be accepted
        assertEquals(10, minConv.convert("10"));
        assertEquals(15, minConv.convert("15"));
        // a value below the minimum must cause an exception (the exact type is not part of the public API,
        // but it is guaranteed to be a RuntimeException)
        assertThrows(RuntimeException.class, () -> minConv.convert("9"));
    }

    /**
     * Verify that the returned converter enforces the minimum value when {@code inclusive}
     * is {@code false}. The minimum value itself must be rejected.
     */
    @Test
    void exclusiveMinimumIsRejected_andAboveIsAccepted() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // the minimum value is "10" and it is exclusive
        Converter<Integer> minConv = Converters.minimumValueStringConverter(delegate, "10", false);
        // value strictly greater than 10 must be accepted
        assertEquals(11, minConv.convert("11"));
        assertEquals(20, minConv.convert("20"));
        // the minimum value itself must be rejected
        assertThrows(RuntimeException.class, () -> minConv.convert("10"));
        // and any value below it as well
        assertThrows(RuntimeException.class, () -> minConv.convert("9"));
    }

    /**
     * Verify that the {@code minimumValue} argument is converted using the supplied delegate.
     * If the delegate fails to convert the string, the exception propagates.
     */
    @Test
    void minimumValueConversionFailurePropagates() {
        // a delegate that throws when converting the supplied minimum string
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) (String s) -> {
            throw new NumberFormatException("bad number");
        };
        // the call must propagate the NumberFormatException thrown by the delegate
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> Converters.minimumValueStringConverter(badDelegate, "not-a-number", true));
        assertEquals("bad number", ex.getMessage());
    }

    /**
     * Verify that a {@code null} delegate results in a {@code NullPointerException}
     * (the method does not guard against null arguments).
     */
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(null, "10", true), "A null delegate should cause NullPointerException");
    }

    /**
     * Verify that a {@code null} minimum value string also results in a {@code NullPointerException}
     * because the delegate will be asked to convert it.
     */
    @Test
    void nullMinimumValueStringThrowsNPE() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(delegate, null, true), "A null minimum value string should cause NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] inclusive={2}, value=\"{3}\" → expected={4}")
    @MethodSource("integerCases")
    void integerMinimumValueStringConverter(Converter<Integer> delegate, String minimum, boolean inclusive, String valueToConvert, String expected) {
        // Build the wrapping converter
        Converter<Integer> minConv = Converters.minimumValueStringConverter(delegate, minimum, inclusive);
        if ("IllegalArgumentException".equals(expected)) {
            // Expect a runtime exception when the value violates the minimum constraint
            assertThrows(IllegalArgumentException.class, () -> minConv.convert(valueToConvert), () -> "Expected IllegalArgumentException for value \"" + valueToConvert + "\"");
        } else {
            // Normal conversion – compare the integer result
            Integer result = minConv.convert(valueToConvert);
            assertEquals(Integer.valueOf(expected), result, () -> "Conversion result mismatch for value \"" + valueToConvert + "\"");
        }
    }

    @ParameterizedTest(name = "[{index}] inclusive={2}, value=\"{3}\" → expected={4}")
    @MethodSource("stringCases")
    void stringMinimumValueStringConverter(Converter<String> delegate, String minimum, boolean inclusive, String valueToConvert, String expected) {
        Converter<String> minConv = Converters.minimumValueStringConverter(delegate, minimum, inclusive);
        if ("IllegalArgumentException".equals(expected)) {
            assertThrows(IllegalArgumentException.class, () -> minConv.convert(valueToConvert), () -> "Expected IllegalArgumentException for value \"" + valueToConvert + "\"");
        } else {
            String result = minConv.convert(valueToConvert);
            assertEquals(expected, result, () -> "Conversion result mismatch for value \"" + valueToConvert + "\"");
        }
    }
}
