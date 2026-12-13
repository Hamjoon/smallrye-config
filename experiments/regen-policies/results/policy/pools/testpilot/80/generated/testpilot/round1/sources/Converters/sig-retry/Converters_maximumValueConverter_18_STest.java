package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_STest {

    @Test
    public void testMaximumValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a simple delegate converter that parses an Integer.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // -----------------------------------------------------------------
        // Act – create an inclusive maximum‑value converter (max = 10, inclusive).
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);

        // -----------------------------------------------------------------
        // Assert – values below the maximum are accepted.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // -----------------------------------------------------------------
        // Assert – the maximum value itself is accepted when inclusive = true.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // -----------------------------------------------------------------
        // Act – create an exclusive maximum‑value converter (max = 10, inclusive = false).
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // -----------------------------------------------------------------
        // Assert – values below the maximum are still accepted.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));

        // -----------------------------------------------------------------
        // Assert – the maximum value must be rejected when inclusive = false.
        // -----------------------------------------------------------------
        try {
            exclusive.convert("10");
            fail("Expected an exception because the value equals the exclusive maximum");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific (ConfigException, IllegalArgumentException, …)
            // – we only verify that the message mentions the configured maximum.
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // -----------------------------------------------------------------
        // Verify that the delegate converter was invoked for each conversion request.
        // -----------------------------------------------------------------
        Mockito.verify(delegate, Mockito.times(4)).convert(Mockito.anyString());
    }
}
