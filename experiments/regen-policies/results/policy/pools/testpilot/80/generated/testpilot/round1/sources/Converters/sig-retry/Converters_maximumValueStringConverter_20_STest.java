package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_20_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- inclusive = true ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(9), inclusiveConverter.convert("9"));
        // the maximum itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // a value greater than the maximum must cause an exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (inclusive)");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // ---------- inclusive = false ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", false);

        // values below the maximum are still accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));

        // the maximum itself must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value == maximum (exclusive)");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // a value greater than the maximum must also be rejected
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (exclusive)");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
