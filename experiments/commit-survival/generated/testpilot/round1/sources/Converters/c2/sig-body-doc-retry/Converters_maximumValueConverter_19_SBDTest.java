package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_maximumValueConverter_19_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;
        Comparator<Integer> comparator = Integer::compare;

        // ---------- Inclusive maximum (value == maximum is allowed) ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(
                comparator,
                delegate,
                10,               // maximum value
                true);            // inclusive

        // Values below the maximum should be converted successfully
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // The maximum value itself should also be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Values above the maximum must cause an IllegalArgumentException with the correct message
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.maximumValueExceeded(comparator, 10, true).getMessage();
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // ---------- Exclusive maximum (value == maximum is NOT allowed) ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(
                comparator,
                delegate,
                10,               // maximum value
                false);           // exclusive

        // Values below the maximum are still accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));

        // The maximum value itself must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.maximumValueExceeded(comparator, 10, false).getMessage();
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // ---------- Null argument validation ----------
        try {
            Converters.maximumValueConverter(null, delegate, 10, true);
            fail("Expected NullPointerException for null comparator");
        } catch (NullPointerException ignored) {
        }

        try {
            Converters.maximumValueConverter(comparator, null, 10, true);
            fail("Expected NullPointerException for null delegate");
        } catch (NullPointerException ignored) {
        }

        try {
            Converters.maximumValueConverter(comparator, delegate, null, true);
            fail("Expected NullPointerException for null maximum value");
        } catch (NullPointerException ignored) {
        }
    }
}
