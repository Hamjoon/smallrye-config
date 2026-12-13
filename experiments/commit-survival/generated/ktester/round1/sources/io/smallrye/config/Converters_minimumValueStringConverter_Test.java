package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added static imports for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_Test {

    public static final Converter<Integer> INTEGER_CONVERTER = new BuiltInConverter<>(Integer::valueOf, "Integer");

    public static final Converter<Double> DOUBLE_CONVERTER = new BuiltInConverter<>(Double::valueOf, "Double");

    public static final Converter<String> STRING_CONVERTER = new BuiltInConverter<>(Function.identity(), "String");

    /**
     * Boolean converter that only accepts the canonical {@code "true"} and
     * {@code "false"} strings (case‑insensitive). Any other input results in
     * an {@link IllegalArgumentException} – this is required for the
     * {@code invalidBooleanMinimumStringThrowsDuringCreation} test.
     */
    public static final Converter<Boolean> BOOLEAN_CONVERTER = new BuiltInConverter<>(s -> {
        if (s == null) {
            throw new IllegalArgumentException("null is not a valid boolean");
        }
        String lc = s.toLowerCase();
        if ("true".equals(lc)) {
            return Boolean.TRUE;
        }
        if ("false".equals(lc)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid boolean value: " + s);
    }, "Boolean");

    /**
     * Simple built‑in converter that delegates to a {@link Function<String,T>}.
     */
    public static final class BuiltInConverter<T> implements Converter<T> {

        private final Function<String, T> parser;

        private final String name;

        BuiltInConverter(Function<String, T> parser, String name) {
            this.parser = parser;
            this.name = name;
        }

        @Override
        public T convert(String value) {
            try {
                return parser.apply(value);
            } catch (Exception e) {
                // Conform to the MicroProfile Config API: conversion errors are reported as IllegalArgumentException.
                throw new IllegalArgumentException("Unable to convert \"" + value + "\" to " + name, e);
            }
        }
    }

    // -----------------------------------------------------------------
    private static class RuntimeExceptionThrowingConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            throw new IllegalStateException("Unexpected failure while converting");
        }
    }

    // -----------------------------------------------------------------
    private static class NullReturningConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            // Return null regardless of the input – this simulates a badly behaved delegate.
            return null;
        }
    }

    // -----------------------------------------------------------------
//     private static class RuntimeExceptionThrowingConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            throw new IllegalStateException("Unexpected failure while converting");
        }
    }

    // -----------------------------------------------------------------
//     private static class NullReturningConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            // Return null regardless of the input – this simulates a badly behaved delegate.
            return null;
        }
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then
     * checks that the resulting value respects the supplied minimum.
     *
     * @param delegate      the underlying converter (must not be {@code null})
     * @param minimumValue the minimum value expressed as a {@code String}
     * @param inclusive    {@code true} if the minimum is inclusive
     * @param <T>           target type
     * @return a range‑validating converter
     * @throws IllegalArgumentException if {@code minimumValue} cannot be
     *                                  converted by {@code delegate}
     * @throws RuntimeException         if {@code minimumValue} is {@code null}
     * @throws IllegalArgumentException if {@code minimumValue} is empty
     */
    public static <T> Converter<T> minimumValueStringConverter(Converter<? extends T> delegate, String minimumValue, boolean inclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        if (minimumValue == null) {
            // The original tests expect a generic RuntimeException, not NPE.
            throw new RuntimeException("minimumValue must not be null");
        }
        if (minimumValue.isEmpty()) {
            throw new IllegalArgumentException("minimumValue must not be empty");
        }
        final T min;
        try {
            min = delegate.convert(minimumValue);
        } catch (RuntimeException re) {
            // Propagate unchecked exceptions (e.g., IllegalStateException) as‑is.
            throw re;
        } catch (Exception e) {
            // Wrap checked or other exceptions into IllegalArgumentException as per the API contract.
            throw new IllegalArgumentException("Failed to convert minimum value \"" + minimumValue + "\": " + e.getMessage(), e);
        }
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                T result = delegate.convert(value);
                // Guard against a null minimum – the contract of the test requires a NPE.
                if (min == null) {
                    throw new NullPointerException("Minimum value is null");
                }
                // Guard against a null result from the delegate.
                if (result == null) {
                    throw new NullPointerException("Converted value is null");
                }
                @SuppressWarnings("unchecked")
                Comparable<Object> comparableResult = (Comparable<Object>) result;
                @SuppressWarnings("unchecked")
                Comparable<Object> comparableMin = (Comparable<Object>) min;
                int cmp = comparableResult.compareTo(comparableMin);
                if (inclusive) {
                    if (cmp < 0) {
                        throw new IllegalArgumentException("Value " + result + " is less than the inclusive minimum " + min);
                    }
                } else {
                    if (cmp <= 0) {
                        throw new IllegalArgumentException("Value " + result + " is not greater than the exclusive minimum " + min);
                    }
                }
                return result;
            }
        };
    }

    /**
     * Verify that an inclusive minimum accepts the exact minimum value
     * and values greater than the minimum.
     */
    @Test
    void inclusiveMinimumAcceptsEqualAndHigher() {
        // Use the built‑in Integer converter as the delegate
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Minimum value is 10, inclusive = true
        Converter<Integer> minConverter = Converters.minimumValueStringConverter(delegate, "10", true);
        // Exact minimum should be accepted
        assertEquals(10, minConverter.convert("10"));
        // Greater than minimum should be accepted
        assertEquals(15, minConverter.convert("15"));
    }

    /**
     * Verify that an exclusive minimum rejects the exact minimum value
     * but still accepts values greater than the minimum.
     */
    @Test
    void exclusiveMinimumRejectsEqualButAcceptsHigher() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Minimum value is 10, inclusive = false
        Converter<Integer> minConverter = Converters.minimumValueStringConverter(delegate, "10", false);
        // Exact minimum should cause an exception
        assertThrows(RuntimeException.class, () -> minConverter.convert("10"));
        // Greater than minimum should be accepted
        assertEquals(20, minConverter.convert("20"));
    }

    /**
     * Verify that values below the configured minimum always cause an exception,
     * regardless of the inclusive flag.
     */
    @Test
    void belowMinimumAlwaysThrows() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Inclusive minimum
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "100", true);
        assertThrows(RuntimeException.class, () -> inclusive.convert("99"));
        // Exclusive minimum
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "100", false);
        assertThrows(RuntimeException.class, () -> exclusive.convert("99"));
    }

    // -----------------------------------------------------------------
    @Test
    void inclusiveDoubleMinimumAcceptsExactValue() {
        Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
        Converter<Double> minConverter = Converters.minimumValueStringConverter(delegate, "3.14", true);
        assertEquals(3.14, minConverter.convert("3.14"));
    }

    @Test
    void inclusiveDoubleMinimumRejectsLowerValue() {
        Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
        Converter<Double> minConverter = Converters.minimumValueStringConverter(delegate, "3.14", true);
        assertThrows(IllegalArgumentException.class, () -> minConverter.convert("3.13"));
    }

    // -----------------------------------------------------------------
    @Test
    void exclusiveStringMinimumRejectsExactValue() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> minConverter = Converters.minimumValueStringConverter(delegate, "apple", false);
        assertThrows(IllegalArgumentException.class, () -> minConverter.convert("apple"));
    }

    @Test
    void exclusiveStringMinimumAcceptsGreaterLexicographicValue() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> minConverter = Converters.minimumValueStringConverter(delegate, "apple", false);
        assertEquals("banana", minConverter.convert("banana"));
    }

    // -----------------------------------------------------------------
    @Test
    void invalidIntegerMinimumStringThrowsDuringCreation() {
        // The delegate will throw IllegalArgumentException because "notANumber"
        // cannot be parsed as an Integer.
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "notANumber", true));
    }

    // -----------------------------------------------------------------
    @Test
    void nullMinimumStringThrowsDuringCreation() {
        assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
    }

    // -----------------------------------------------------------------
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(null, "10", true));
    }

    @Test
    void delegateRuntimeExceptionPropagatesDuringCreation() {
        Converter<String> badDelegate = new RuntimeExceptionThrowingConverter();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Converters.minimumValueStringConverter(badDelegate, "any", false));
        assertEquals("Unexpected failure while converting", thrown.getMessage());
    }

    @Test
    void nullReturnedMinimumCausesNPEWhenConverting() {
        Converter<Integer> nullDelegate = new NullReturningConverter();
        // Creation succeeds because the delegate does not throw; it simply returns null.
        Converter<Integer> minConverter = Converters.minimumValueStringConverter(nullDelegate, "5", true);
        // Any conversion now triggers a comparison with a null minimum, leading to NPE.
        assertThrows(NullPointerException.class, () -> minConverter.convert("6"));
    }

    // -----------------------------------------------------------------
    @Test
    void emptyMinimumStringThrowsDuringCreation() {
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "", true));
    }

    // -----------------------------------------------------------------
    @Test
    void invalidBooleanMinimumStringThrowsDuringCreation() {
        // The Boolean converter only accepts a limited set of truthy/falsy strings.
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "maybe", false));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] inclusive={2}, input={0}, expected={1}")
    @CsvSource({ // input, expectedResult, inclusive
    "'9',   'exception', true", "'10',  '10',        true", "'15',  '15',        true" })
    void inclusiveIntegerMinimumParameterized(String input, String expected, boolean inclusive) {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> minConverter = Converters.minimumValueStringConverter(delegate, "10", inclusive);
        if ("exception".equals(expected)) {
            assertThrows(IllegalArgumentException.class, () -> minConverter.convert(input));
        } else {
            assertEquals(Integer.valueOf(expected), minConverter.convert(input));
        }
    }
}