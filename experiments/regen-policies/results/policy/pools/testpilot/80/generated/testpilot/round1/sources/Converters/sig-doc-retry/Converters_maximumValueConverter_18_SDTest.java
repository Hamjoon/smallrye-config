package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.Converter; // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_18_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // -----------------------------------------------------------------
        // 1) happy path – value is below the maximum (inclusive = true)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("below")).thenReturn(5); // 5 < 10

        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(delegate, 10, true);
        Integer result = inclusiveConverter.convert("below");
        assertEquals(Integer.valueOf(5), result);

        // -----------------------------------------------------------------
        // 2) inclusive maximum – value equals the maximum, conversion succeeds
        // -----------------------------------------------------------------
        Mockito.when(delegate.convert("equalInclusive")).thenReturn(10); // 10 == 10
        Converter<Integer> inclusiveEqConverter = Converters.maximumValueConverter(delegate, 10, true);
        Integer resultEq = inclusiveEqConverter.convert("equalInclusive");
        assertEquals(Integer.valueOf(10), resultEq);

        // -----------------------------------------------------------------
        // 3) exclusive maximum – value equals the maximum, conversion must fail
        // -----------------------------------------------------------------
        Mockito.when(delegate.convert("equalExclusive")).thenReturn(10); // 10 == 10
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(delegate, 10, false);
        try {
            exclusiveConverter.convert("equalExclusive");
            fail("Expected an exception because the value equals the exclusive maximum");
        } catch (Exception e) {
            // The implementation uses ConfigMessages which returns a ConfigException (runtime)
            // We only need to verify that an exception is thrown and that its message mentions the max value.
            String msg = e.getMessage();
            assertNotNull(msg);
            assertTrue(msg.contains("maximum") || msg.contains("max"));
        }

        // -----------------------------------------------------------------
        // 4) exclusive maximum – value greater than the maximum, conversion must fail
        // -----------------------------------------------------------------
        Mockito.when(delegate.convert("greater")).thenReturn(15); // 15 > 10
        try {
            exclusiveConverter.convert("greater");
            fail("Expected an exception because the value exceeds the exclusive maximum");
        } catch (Exception e) {
            String msg = e.getMessage();
            assertNotNull(msg);
            assertTrue(msg.contains("maximum") || msg.contains("max"));
        }

        // -----------------------------------------------------------------
        // Verify that the delegate's convert method was called the expected number of times
        // -----------------------------------------------------------------
        Mockito.verify(delegate, Mockito.times(4)).convert(Mockito.anyString());
    }
}
