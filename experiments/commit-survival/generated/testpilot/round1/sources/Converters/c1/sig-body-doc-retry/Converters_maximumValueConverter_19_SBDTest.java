package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueConverter_19_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // A simple delegate that parses an integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Comparator for Integer
        Comparator<Integer> comparator = Integer::compare;

        // Inclusive maximum = 10
        Converter<Integer> inclusive = Converters.maximumValueConverter(comparator, delegate, 10, true);
        // Exclusive maximum = 10
        Converter<Integer> exclusive = Converters.maximumValueConverter(comparator, delegate, 10, false);

        // ---- Inclusive checks ----
        // Values below the maximum should be accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // The maximum itself should be accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // ---- Exclusive checks ----
        // Values below the maximum should be accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));
        // The maximum itself must be rejected when exclusive
        try {
            exclusive.convert("10");
            fail("Expected an exception because value equals the exclusive maximum");
        } catch (Exception e) {
            // Expected – the exact exception type/message is implementation‑specific,
            // we only verify that an exception is thrown.
        }

        // Values above the maximum must be rejected for both converters
        try {
            inclusive.convert("11");
            fail("Expected an exception because value exceeds the inclusive maximum");
        } catch (Exception e) {
            // Expected
        }
        try {
            exclusive.convert("11");
            fail("Expected an exception because value exceeds the exclusive maximum");
        } catch (Exception e) {
            // Expected
        }

        // ---- Delegate exception propagation ----
        // A delegate that always throws should have its exception propagated
        Converter<Integer> failingDelegate = s -> {
            throw new IllegalArgumentException("delegate failure");
        };
        Converter<Integer> wrapped = Converters.maximumValueConverter(comparator, failingDelegate, 10, true);
        try {
            wrapped.convert("1");
            fail("Expected the delegate's exception to be propagated");
        } catch (IllegalArgumentException e) {
            assertEquals("delegate failure", e.getMessage());
        }
    }
}
