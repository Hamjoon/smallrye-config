package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // -----------------------------------------------------------------
        // 1. Normal behaviour – inclusive minimum
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate conversion of the minimum string
        Mockito.when(delegate.convert("10")).thenReturn(10);
        // delegate conversion of other test strings
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        // Build the inclusive converter
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "10", true);

        // value greater than minimum should be accepted
        assertThat(inclusive.convert("15"), Matchers.is(15));

        // value equal to minimum should be accepted
        assertThat(inclusive.convert("10"), Matchers.is(10));

        // value lower than minimum should cause IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2. Normal behaviour – exclusive minimum
        // -----------------------------------------------------------------
        // delegate conversion for exclusive test (reuse same mock)
        Mockito.when(delegate.convert("11")).thenReturn(11);
        // Build the exclusive converter
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "10", false);

        // value greater than minimum should be accepted
        assertThat(exclusive.convert("11"), Matchers.is(11));

        // value equal to minimum should cause IllegalArgumentException
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 3. Illegal minimum value – delegate fails to convert the supplied minimum string
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(badDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot convert"));

        try {
            Converters.minimumValueStringConverter(badDelegate, "bad", true);
            fail("Expected IllegalArgumentException because the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
