package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converters_minimumValueStringConverter_16_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- happy path, inclusive -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate conversion of the minimum value string
        when(delegate.convert("10")).thenReturn(10);
        // delegate conversion of normal values
        when(delegate.convert("15")).thenReturn(15);
        when(delegate.convert("10")).thenReturn(10);
        when(delegate.convert("5")).thenReturn(5);

        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", true);

        // value equal to minimum should be accepted (inclusive)
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than minimum should be accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        // value lower than minimum should be rejected
        try {
            inclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- happy path, exclusive -----
        // reuse the same delegate (behaviour already stubbed)
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", false);

        // value equal to minimum should be rejected (exclusive)
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }
        // value greater than minimum should be accepted
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));

        // ----- illegal minimum value conversion -----
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // Simulate conversion failure for the supplied minimum string
        when(badDelegate.convert("bad")).thenThrow(new NumberFormatException("Not a number"));

        try {
            Converters.minimumValueStringConverter(badDelegate, "bad", true);
            fail("Expected IllegalArgumentException when minimum value conversion fails");
        } catch (IllegalArgumentException e) {
            // expected – the method should wrap conversion failures in IllegalArgumentException
        }

        // Verify that delegate.convert was called for the minimum value in the successful cases
        verify(delegate, times(2)).convert("10"); // once for inclusive, once for exclusive
    }
}
