package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_21_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple Integer comparator and delegate converter
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- inclusive = true ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // a value above the maximum must cause an exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected an exception for a value greater than the inclusive maximum");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific (ConfigException, IllegalArgumentException, …)
            // but the message should contain the word “maximum”.
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // ---------- inclusive = false ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", false);

        // values strictly below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));

        // the maximum itself must be rejected when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected an exception for a value equal to the exclusive maximum");
        } catch (Exception e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // ---------- invalid maximum value string ----------
        try {
            Converters.maximumValueStringConverter(comparator, delegate, "not-a-number", true);
            fail("Expected IllegalArgumentException when the maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected path – the delegate failed to convert the supplied maximum string
        }
    }
}
