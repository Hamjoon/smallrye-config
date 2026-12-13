package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_minimumValueConverter_14_STest {

    @Test
    public void testMinimumValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that simply returns the Integer parsed from
        // the supplied String.  The delegate is used for both inclusive and
        // exclusive scenarios.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // -----------------------------------------------------------------
        // Act & Assert – inclusive = true (value equal to the minimum is
        // accepted, lower values are rejected).
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.minimumValueConverter(delegate, 10, true);

        // value equal to the minimum – should succeed
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // value lower than the minimum – should throw IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages; we only verify that it
            // mentions the minimum value and that the check is inclusive.
            String expected = ConfigMessages.msg.minimumValueNotMet(10, true);
            assertThat(e.getMessage(), Matchers.containsString(expected));
        }

        // -----------------------------------------------------------------
        // Act & Assert – inclusive = false (value equal to the minimum is
        // rejected, higher values are accepted).
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.minimumValueConverter(delegate, 10, false);

        // value equal to the minimum – should be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            String expected = ConfigMessages.msg.minimumValueNotMet(10, false);
            assertThat(e.getMessage(), Matchers.containsString(expected));
        }

        // value greater than the minimum – should succeed
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
    }
}
