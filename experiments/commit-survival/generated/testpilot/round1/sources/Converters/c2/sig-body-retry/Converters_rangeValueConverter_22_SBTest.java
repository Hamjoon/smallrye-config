package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SBTest {

    @Test
    public void testRangeValueConverter() {
        // ---- Arrange -------------------------------------------------------
        // A simple delegate that parses a String into an Integer.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("20")).thenReturn(20);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("21")).thenReturn(21);

        // Create a range converter that accepts values in [10,20) (10 inclusive, 20 exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);

        // ---- Act & Assert ---------------------------------------------------
        // Value inside the range should be returned unchanged.
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // Minimum value inclusive should be accepted.
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // Values outside the range must cause an IllegalArgumentException with the proper message.
        try {
            rangeConverter.convert("20"); // max exclusive → should fail
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.invalidRangeValue("20", "10", true, "20", false)));
        }

        try {
            rangeConverter.convert("9"); // below minimum → should fail
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.invalidRangeValue("9", "10", true, "20", false)));
        }

        try {
            rangeConverter.convert("21"); // above maximum → should fail
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.invalidRangeValue("21", "10", true, "20", false)));
        }

        // ---- Verify ---------------------------------------------------------
        // Ensure the delegate was invoked for each conversion attempt.
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");
        Mockito.verify(delegate).convert("9");
        Mockito.verify(delegate).convert("21");
    }
}
