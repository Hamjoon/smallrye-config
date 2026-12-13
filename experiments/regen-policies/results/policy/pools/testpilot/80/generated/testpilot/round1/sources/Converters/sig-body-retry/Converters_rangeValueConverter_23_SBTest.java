package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueConverter_23_SBTest {

    @Test
    public void testRangeValueConverter() {
        // Comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate that simply parses the string to an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("20")).thenReturn(20);

        // Create a range converter: [10, 20)  (min inclusive, max exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,               // minimum value
                true,             // min inclusive
                20,               // maximum value
                false             // max exclusive
        );

        // Value inside the range should be returned unchanged
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        Mockito.verify(delegate).convert("15");

        // Value equal to the inclusive minimum should be accepted
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));
        Mockito.verify(delegate).convert("10");

        // Value equal to the exclusive maximum should be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Value below the minimum should be rejected
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Verify that the delegate was invoked for the failing cases as well
        Mockito.verify(delegate).convert("20");
        Mockito.verify(delegate).convert("5");
    }
}
