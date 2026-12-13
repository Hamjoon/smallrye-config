package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_16_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> intDelegate = Integer::valueOf;

        // ---------- Inclusive minimum ----------
        // Minimum value = 10, inclusive = true
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(intDelegate, "10", true);

        // Values equal to or greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- Exclusive minimum ----------
        // Minimum value = 10, inclusive = false
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(intDelegate, "10", false);

        // Values strictly greater than the minimum should be accepted
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));

        // Values equal to the minimum must cause an IllegalArgumentException when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Values below the minimum must also cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
