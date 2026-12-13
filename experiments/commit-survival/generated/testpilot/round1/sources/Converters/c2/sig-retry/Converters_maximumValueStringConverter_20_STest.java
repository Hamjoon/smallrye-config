package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that converts the string representation of
        // an integer into an Integer instance.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);

        // -----------------------------------------------------------------
        // Act – create an inclusive and an exclusive maximum‑value converter.
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);

        // -----------------------------------------------------------------
        // Assert – values below the maximum are accepted for both converters.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));

        // -----------------------------------------------------------------
        // Assert – the inclusive converter accepts the maximum value itself.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // -----------------------------------------------------------------
        // Assert – the exclusive converter rejects the maximum value.
        // -----------------------------------------------------------------
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for exclusive maximum value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // -----------------------------------------------------------------
        // Assert – both converters reject values greater than the maximum.
        // -----------------------------------------------------------------
        try {
            inclusive.convert("15");
            fail("Expected IllegalArgumentException for value above maximum (inclusive)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        try {
            exclusive.convert("15");
            fail("Expected IllegalArgumentException for value above maximum (exclusive)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }
    }
}
