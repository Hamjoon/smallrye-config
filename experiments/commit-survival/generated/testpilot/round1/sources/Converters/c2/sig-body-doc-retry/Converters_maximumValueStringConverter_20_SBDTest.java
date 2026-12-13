package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // -----------------------------------------------------------------
        // 1. Normal behaviour – inclusive maximum
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate conversion for the maximum value itself
        Mockito.when(delegate.convert("10")).thenReturn(10);
        // delegate conversion for values below the maximum
        Mockito.when(delegate.convert("5")).thenReturn(5);
        // delegate conversion for a value above the maximum (used later)
        Mockito.when(delegate.convert("15")).thenReturn(15);

        // Build the inclusive‑max converter
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);

        // Verify that the delegate was asked to convert the maximum value during construction
        Mockito.verify(delegate).convert("10");

        // Values below the maximum are accepted
        assertThat(inclusive.convert("5"), is(5));
        // The maximum itself is accepted when inclusive = true
        assertThat(inclusive.convert("10"), is(10));

        // -----------------------------------------------------------------
        // 2. Normal behaviour – exclusive maximum
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);

        // Value below the maximum is still accepted
        assertThat(exclusive.convert("5"), is(5));

        // The maximum itself must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected an IllegalArgumentException because the value equals the exclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages – we only check that an exception is thrown
            assertTrue(e.getMessage().contains("maximum"));
        }

        // -----------------------------------------------------------------
        // 3. Failure when the supplied maximum string cannot be converted
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(badDelegate.convert("not-a-number"))
               .thenThrow(new IllegalArgumentException("cannot convert"));

        try {
            Converters.maximumValueStringConverter(badDelegate, "not-a-number", true);
            fail("Expected IllegalArgumentException because the maximum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // Expected – the cause is the delegate conversion failure
            assertEquals("cannot convert", e.getMessage());
        }
    }
}
