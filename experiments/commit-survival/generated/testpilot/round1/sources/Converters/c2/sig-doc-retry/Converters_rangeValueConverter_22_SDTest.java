package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SDTest {

    @Test
    public void testRangeValueConverter() {
        // --------------------------------------------------------------------
        // 1. Set‑up a delegate converter that simply parses an integer from a
        //    string.  Using a mock makes it easy to verify that the delegate is
        //    actually invoked.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // --------------------------------------------------------------------
        // 2. Inclusive range [10, 20]
        // --------------------------------------------------------------------
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate,
                10, true,   // minimum = 10, inclusive
                20, true); // maximum = 20, inclusive

        // values inside the range
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        // values on the boundaries (inclusive)
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // --------------------------------------------------------------------
        // 3. Exclusive range (10, 20) – both ends are *not* inclusive
        // --------------------------------------------------------------------
        Converter<Integer> exclusive = Converters.rangeValueConverter(delegate,
                10, false,  // minimum = 10, exclusive
                20, false); // maximum = 20, exclusive

        // a value strictly inside the range should succeed
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // values equal to the boundaries must cause a ConfigException
        try {
            exclusive.convert("10");
            fail("Expected ConfigException for value equal to exclusive minimum");
        } catch (ConfigException expected) {
            // expected – optionally verify the message contains the bounds
            assertTrue(expected.getMessage().contains("10"));
            assertTrue(expected.getMessage().contains("20"));
        }

        try {
            exclusive.convert("20");
            fail("Expected ConfigException for value equal to exclusive maximum");
        } catch (ConfigException expected) {
            // expected
            assertTrue(expected.getMessage().contains("10"));
            assertTrue(expected.getMessage().contains("20"));
        }

        // --------------------------------------------------------------------
        // 4. Verify that the delegate converter was actually called for each
        //    conversion attempt.
        // --------------------------------------------------------------------
        Mockito.verify(delegate, Mockito.atLeastOnce()).convert(Mockito.anyString());
    }
}
