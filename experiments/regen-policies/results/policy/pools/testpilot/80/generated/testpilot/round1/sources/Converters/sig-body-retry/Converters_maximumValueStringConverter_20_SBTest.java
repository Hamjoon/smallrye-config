package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converters_maximumValueStringConverter_20_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive maximum test ----------
        // maximum = 10, inclusive = true
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", true);

        // Values below the maximum should be accepted
        assertThat(inclusiveConverter.convert("5"), is(5));
        // The maximum value itself should be accepted
        assertThat(inclusiveConverter.convert("10"), is(10));

        // Values above the maximum must cause an exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- Exclusive maximum test ----------
        // maximum = 10, inclusive = false
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", false);

        // Values below the maximum should be accepted
        assertThat(exclusiveConverter.convert("9"), is(9));

        // The maximum value itself must be rejected when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Values above the maximum must also be rejected
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
