package io.smallrye.config;

import java.util.Comparator;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_minimumValueConverter_15_STest {

    @Test
    public void testMinimumValueConverter() {
        // Comparator for Integer
        Comparator<Integer> intComparator = Integer::compare;

        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive minimum (value >= 10 is allowed) ----------
        Converter<Integer> inclusiveConv = Converters.minimumValueConverter(intComparator, delegate, 10, true);

        // Values above the minimum should be returned unchanged
        assertEquals(Integer.valueOf(12), inclusiveConv.convert("12"));
        // The exact minimum value is allowed when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConv.convert("10"));

        // A value below the minimum must cause an IllegalArgumentException
        try {
            inclusiveConv.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending value and the configured minimum
            assertThat(e.getMessage(), allOf(containsString("9"), containsString("10")));
        }

        // ---------- Exclusive minimum (value > 10 is allowed) ----------
        Converter<Integer> exclusiveConv = Converters.minimumValueConverter(intComparator, delegate, 10, false);

        // Values strictly greater than the minimum should be returned unchanged
        assertEquals(Integer.valueOf(11), exclusiveConv.convert("11"));
        // The exact minimum value is NOT allowed when inclusive = false
        try {
            exclusiveConv.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), allOf(containsString("10"), containsString("10")));
        }

        // A value below the minimum must also cause an IllegalArgumentException
        try {
            exclusiveConv.convert("5");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), allOf(containsString("5"), containsString("10")));
        }
    }
}
