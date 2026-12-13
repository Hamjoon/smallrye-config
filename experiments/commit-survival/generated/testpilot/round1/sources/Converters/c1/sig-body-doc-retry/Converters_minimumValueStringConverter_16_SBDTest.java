package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class Converters_minimumValueStringConverter_16_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- 1. happy‑path inclusive -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate conversion of the *minimum* value
        when(delegate.convert("10")).thenReturn(10);
        // delegate conversion of regular values
        when(delegate.convert("15")).thenReturn(15);
        // same value for actual conversion (the stub above already covers this)

        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "10", true);

        // the delegate should have been asked to convert the minimum value once during creation
        verify(delegate, times(1)).convert("10");

        // values >= minimum are accepted
        assertThat(inclusive.convert("15"), is(15));
        assertThat(inclusive.convert("10"), is(10));

        // ----- 2. exclusive -----------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "10", false);

        // values > minimum are accepted
        assertThat(exclusive.convert("15"), is(15));

        // value equal to the minimum must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }

        // ----- 3. illegal minimum value (delegate cannot convert it) -----------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        when(badDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot convert"));

        try {
            Converters.minimumValueStringConverter(badDelegate, "bad", true);
            fail("Expected IllegalArgumentException because the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }

        // verify that the bad delegate was indeed asked to convert the bad minimum
        verify(badDelegate, times(1)).convert("bad");
    }
}
