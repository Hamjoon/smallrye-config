package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.IllegalFormatException;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_Test {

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
