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
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);

        // Values below the maximum are accepted
        assertThat(inclusive.convert("9"), is(9));
        // Value equal to the maximum is accepted when inclusive = true
        assertThat(inclusive.convert("10"), is(10));

        // Value above the maximum must cause an IllegalArgumentException
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected – message is implementation‑specific, we only assert the type
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);

        // Values below the maximum are still accepted
        assertThat(exclusive.convert("9"), is(9));

        // Value equal to the maximum must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ---------- Invalid maximum value ----------
        try {
            // "abc" cannot be converted to Integer, so the factory method must fail
            Converters.maximumValueStringConverter(delegate, "abc", true);
            fail("Expected IllegalArgumentException when the maximum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
