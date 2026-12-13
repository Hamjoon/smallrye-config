package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // ----- arrange -------------------------------------------------------
        // a simple delegate that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("2")).thenReturn(2);
        Mockito.when(delegate.convert("12")).thenReturn(12);

        // create a range‑checking converter: allowed values are [3,10] (inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                delegate,
                3,               // minimum value
                true,            // min inclusive
                10,              // maximum value
                true);           // max inclusive

        // ----- act & assert ---------------------------------------------------
        // value inside the range should be returned unchanged
        Integer inside = rangeConverter.convert("5");
        assertEquals(Integer.valueOf(5), inside);
        // verify that the delegate was actually called
        Mockito.verify(delegate).convert("5");

        // value below the minimum should cause an IllegalArgumentException
        try {
            rangeConverter.convert("2");
            fail("Expected IllegalArgumentException for value below the minimum");
        } catch (IllegalArgumentException e) {
            // the message is produced by ConfigMessages.msg.invalidValueRange(...)
            String expectedMsg = ConfigMessages.msg.invalidValueRange("2", "3", true, "10", true);
            assertThat(e.getMessage(), Matchers.containsString(expectedMsg));
        }

        // value above the maximum should also cause an IllegalArgumentException
        try {
            rangeConverter.convert("12");
            fail("Expected IllegalArgumentException for value above the maximum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.invalidValueRange("12", "3", true, "10", true);
            assertThat(e.getMessage(), Matchers.containsString(expectedMsg));
        }

        // verify that the delegate was called for the out‑of‑range values as well
        Mockito.verify(delegate).convert("2");
        Mockito.verify(delegate).convert("12");
    }
}
