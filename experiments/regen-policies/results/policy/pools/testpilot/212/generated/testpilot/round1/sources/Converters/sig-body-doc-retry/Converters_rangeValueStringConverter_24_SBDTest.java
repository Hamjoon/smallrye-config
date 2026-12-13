package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_rangeValueStringConverter_24_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // ----- happy path: valid range conversion -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        // conversion of the bounds
        when(delegate.convert("10")).thenReturn(10);
        when(delegate.convert("20")).thenReturn(20);
        // conversion of regular values
        when(delegate.convert("15")).thenReturn(15);
        when(delegate.convert("5")).thenReturn(5);
        when(delegate.convert("25")).thenReturn(25);

        // min inclusive, max exclusive
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(delegate,
                "10", true, "20", false);

        // value inside the range
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // value equal to the inclusive minimum
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // value equal to the exclusive maximum -> should fail
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected – message comes from ConfigMessages, we only verify the type
        }

        // value below the minimum -> should fail
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- error path: delegate fails to convert a bound -----
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = mock(Converter.class);
        // simulate failure when converting the minimum bound
        when(badDelegate.convert("10")).thenThrow(new IllegalArgumentException("cannot convert"));
        // the maximum bound conversion is not reached, but we stub it anyway
        when(badDelegate.convert("20")).thenReturn(20);

        try {
            Converters.rangeValueStringConverter(badDelegate, "10", true, "20", true);
            fail("Expected IllegalArgumentException when delegate cannot convert the minimum bound");
        } catch (IllegalArgumentException e) {
            // expected – the method should propagate the delegate's conversion failure
        }
    }
}
