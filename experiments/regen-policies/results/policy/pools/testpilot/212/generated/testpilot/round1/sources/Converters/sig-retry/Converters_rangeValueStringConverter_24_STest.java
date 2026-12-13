package io.smallrye.config;

import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_24_STest {

    @Test
    public void testRangeValueStringConverter() {
        // ----- arrange -------------------------------------------------------
        // a delegate that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // create a range‑checking converter: [10,20] (both inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "10", true,   // minimum value = 10, inclusive
                "20", true    // maximum value = 20, inclusive
        );

        // ----- act & assert ---------------------------------------------------
        // values inside the range should be converted normally
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));
        assertEquals(Integer.valueOf(20), rangeConverter.convert("20"));

        // verify that the delegate was actually invoked for the successful cases
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // values below the minimum must cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            // the message is produced by ConfigMessages; we only check that it mentions the bound
            assertTrue(e.getMessage().contains("10"));
        }

        // values above the maximum must also cause an IllegalArgumentException
        try {
            rangeConverter.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("20"));
        }

        // ----- additional scenario: exclusive bounds -------------------------
        // create a new converter with exclusive bounds (10,20)
        Converter<Integer> exclusiveConverter = Converters.rangeValueStringConverter(
                delegate,
                "10", false,   // exclusive minimum
                "20", false    // exclusive maximum
        );

        // boundary values must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            exclusiveConverter.convert("20");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException ignored) {
        }

        // a value strictly inside the exclusive range still works
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));
    }
}
