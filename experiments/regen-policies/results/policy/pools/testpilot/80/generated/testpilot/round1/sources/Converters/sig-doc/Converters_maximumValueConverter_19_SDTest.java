package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_maximumValueConverter_19_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock a delegate converter that parses a String into an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // ---------- Inclusive maximum (max = 10, inclusive = true) ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(
                comparator,
                delegate,
                10,
                true);

        // Values below the maximum should be converted successfully
        assertEquals(Integer.valueOf(9), inclusiveConverter.convert("9"));
        // Value equal to the maximum should also be accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value above the maximum must cause a ConfigException
        try {
            inclusiveConverter.convert("11");
            fail("Expected a ConfigException because the value exceeds the inclusive maximum");
        } catch (Exception e) {
            assertThat(e, instanceOf(ConfigException.class));
            // The message should contain information about the maximum value constraint
            assertThat(e.getMessage(), containsString("maximum"));
        }

        // ---------- Exclusive maximum (max = 10, inclusive = false) ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(
                comparator,
                delegate,
                10,
                false);

        // Values below the maximum are still accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));

        // Value equal to the maximum must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected a ConfigException because the value equals the exclusive maximum");
        } catch (Exception e) {
            assertThat(e, instanceOf(ConfigException.class));
            assertThat(e.getMessage(), containsString("maximum"));
        }
    }
}
