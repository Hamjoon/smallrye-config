package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // --------------------------------------------------------------------
        // Arrange – a mock delegate that converts String → Integer
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // conversion of the *minimum* value (used during construction)
        Mockito.when(delegate.convert("10")).thenReturn(10);
        // conversion of values used later in the test
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // --------------------------------------------------------------------
        // Act – create an inclusive minimum‑value converter (minimum = 10)
        // --------------------------------------------------------------------
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", true);

        // --------------------------------------------------------------------
        // Assert – the delegate must have been used to convert the minimum value
        // --------------------------------------------------------------------
        Mockito.verify(delegate, Mockito.times(1)).convert("10");

        // --------------------------------------------------------------------
        // Assert – values equal to or greater than the minimum are accepted
        // --------------------------------------------------------------------
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // --------------------------------------------------------------------
        // Assert – a value below the minimum causes an IllegalArgumentException
        // --------------------------------------------------------------------
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // --------------------------------------------------------------------
        // Act – create an exclusive minimum‑value converter (minimum = 10)
        // --------------------------------------------------------------------
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", false);

        // --------------------------------------------------------------------
        // Assert – the delegate is called again for the minimum value during construction
        // --------------------------------------------------------------------
        Mockito.verify(delegate, Mockito.times(2)).convert("10"); // total calls now 2

        // --------------------------------------------------------------------
        // Assert – the minimum value itself is now rejected
        // --------------------------------------------------------------------
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // --------------------------------------------------------------------
        // Assert – values strictly greater than the minimum are accepted
        // --------------------------------------------------------------------
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));
    }
}
