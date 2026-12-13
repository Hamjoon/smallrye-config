package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_maximumValueStringConverter_20_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(delegate, "100", true);

        // values <= 100 should be accepted
        assertEquals(Integer.valueOf(100), inclusiveConverter.convert("100"));
        assertEquals(Integer.valueOf(99), inclusiveConverter.convert("99"));

        // value > 100 must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("101");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("maximum"));
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(delegate, "100", false);

        // values < 100 should be accepted
        assertEquals(Integer.valueOf(99), exclusiveConverter.convert("99"));

        // value == 100 must cause an IllegalArgumentException because the bound is exclusive
        try {
            exclusiveConverter.convert("100");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("maximum"));
        }

        // ---------- Invalid maximum value string ----------
        try {
            Converters.maximumValueStringConverter(delegate, "not-a-number", true);
            fail("Expected IllegalArgumentException when the maximum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // The message should indicate a conversion problem; exact wording is not asserted
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }
}
