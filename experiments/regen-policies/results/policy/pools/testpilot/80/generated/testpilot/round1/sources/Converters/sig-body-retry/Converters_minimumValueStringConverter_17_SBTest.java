package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- Arrange ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // Stub the delegate conversion for the values we will use
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("12")).thenReturn(12);
        Mockito.when(delegate.convert("9")).thenReturn(9);

        Comparator<Integer> comparator = Integer::compareTo;

        // ----- Act -------------------------------------------------------------
        // inclusive = true
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                comparator, delegate, "10", true);

        // exclusive = false
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                comparator, delegate, "10", false);

        // ----- Assert ----------------------------------------------------------
        // Verify that the delegate was used to convert the minimum value during creation
        Mockito.verify(delegate, Mockito.times(1)).convert("10");

        // 1. Inclusive converter – value equal to minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // 2. Inclusive converter – value greater than minimum should be accepted
        assertEquals(Integer.valueOf(12), inclusiveConverter.convert("12"));
        // 3. Inclusive converter – value lower than minimum should be rejected
        try {
            inclusiveConverter.convert("9");
            fail("Expected ConfigException for value below minimum (inclusive)");
        } catch (ConfigException expected) {
            // expected
        }

        // 4. Exclusive converter – value equal to minimum should be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException for value equal to minimum (exclusive)");
        } catch (ConfigException expected) {
            // expected
        }

        // 5. Exclusive converter – value greater than minimum should be accepted
        assertEquals(Integer.valueOf(12), exclusiveConverter.convert("12"));
        // 6. Exclusive converter – value lower than minimum should be rejected
        try {
            exclusiveConverter.convert("9");
            fail("Expected ConfigException for value below minimum (exclusive)");
        } catch (ConfigException expected) {
            // expected
        }

        // Verify that the delegate was called for each conversion request
        Mockito.verify(delegate, Mockito.times(2)).convert("12"); // once per converter
        Mockito.verify(delegate, Mockito.times(2)).convert("9");  // once per converter
    }
}

/* -------------------------------------------------------------------------
 * Minimal stubs for missing types in the test environment.
 * -------------------------------------------------------------------------
 */
class ConfigException extends RuntimeException {
    ConfigException(String message) {
        super(message);
    }

    ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}

interface Converter<T> {
    T convert(String value);
}
