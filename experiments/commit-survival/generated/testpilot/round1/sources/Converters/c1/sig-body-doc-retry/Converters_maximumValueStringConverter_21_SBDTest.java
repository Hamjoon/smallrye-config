package io.smallrye.config;

import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_21_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- Setup a simple Integer delegate converter and natural order comparator -----
        Converter<Integer> intDelegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Comparator<Integer> naturalOrder = Integer::compareTo;

        // ----- Inclusive = true, maximum = 10 -----
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder, intDelegate, "10", true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // a value above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected – the message comes from ConfigMessages
            assertTrue(e.getMessage().contains("maximum"));
        }

        // ----- Inclusive = false, maximum = 10 -----
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder, intDelegate, "10", false);

        // values below the maximum are still accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // the maximum itself is NOT accepted when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("maximum"));
        }

        // ----- Invalid maximum value string – should fail at creation time -----
        try {
            Converters.maximumValueStringConverter(
                    naturalOrder, intDelegate, "not-a-number", true);
            fail("Expected IllegalArgumentException because the maximum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // The delegate conversion fails, propagating the IllegalArgumentException
            assertTrue(e.getMessage().contains("not-a-number"));
        }
    }
}
