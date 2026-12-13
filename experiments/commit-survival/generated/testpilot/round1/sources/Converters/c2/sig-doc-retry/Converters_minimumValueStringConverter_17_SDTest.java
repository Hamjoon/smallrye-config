package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Comparator;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_17_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- Setup common objects -------------------------------------------------
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate converter so we can verify interactions and control conversion results
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // Stubbing normal conversions
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("11")).thenReturn(11);
        Mockito.when(delegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot convert"));

        // ----- Inclusive minimum (>= 10) --------------------------------------------
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(
                comparator, delegate, "10", true);

        // values above the minimum are accepted
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        // the minimum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // value below the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.minimumValueNotMet("5", "10", true)));
        }

        // verify delegate was used for the strings we passed
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("5");

        // ----- Exclusive minimum (< 10 is rejected, 10 is rejected) -----------------
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(
                comparator, delegate, "10", false);

        // value strictly greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));

        // the exact minimum must be rejected when inclusive = false
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.minimumValueNotMet("10", "10", false)));
        }

        // ----- Illegal minimum value (cannot be converted) -------------------------
        try {
            Converters.minimumValueStringConverter(comparator, delegate, "bad", true);
            fail("Expected IllegalArgumentException when the supplied minimum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // The message should contain the original cause message
            assertThat(e.getMessage(), Matchers.containsString("cannot convert"));
        }

        // Ensure no extra interactions with the mock
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
