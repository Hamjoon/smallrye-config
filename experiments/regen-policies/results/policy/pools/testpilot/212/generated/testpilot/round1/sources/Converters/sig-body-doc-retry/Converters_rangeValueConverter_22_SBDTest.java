package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // -----------------------------------------------------------------
        // 1. Set‑up a mock delegate that simply parses an Integer from a String
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("1")).thenReturn(1);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("0")).thenReturn(0);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // -----------------------------------------------------------------
        // 2. Create a range‑checking converter: [1,10] (both inclusive)
        // -----------------------------------------------------------------
        Converter<Integer> inclusiveRange = Converters.rangeValueConverter(delegate,
                1, true,   // minimum = 1, inclusive
                10, true); // maximum = 10, inclusive

        // -----------------------------------------------------------------
        // 3. Values inside the range must be returned unchanged
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(5), inclusiveRange.convert("5"));
        assertEquals(Integer.valueOf(1), inclusiveRange.convert("1"));
        assertEquals(Integer.valueOf(10), inclusiveRange.convert("10"));

        // -----------------------------------------------------------------
        // 4. Values outside the range must cause an IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            inclusiveRange.convert("0");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("1"));
        }

        try {
            inclusiveRange.convert("11");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("10"));
        }

        // -----------------------------------------------------------------
        // 5. Verify that the delegate was actually invoked for each call
        // -----------------------------------------------------------------
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("1");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("0");
        Mockito.verify(delegate).convert("11");

        // -----------------------------------------------------------------
        // 6. Create a range‑checking converter: (1,10) (both exclusive)
        // -----------------------------------------------------------------
        Converter<Integer> exclusiveRange = Converters.rangeValueConverter(delegate,
                1, false,   // minimum = 1, exclusive
                10, false); // maximum = 10, exclusive

        // -----------------------------------------------------------------
        // 7. Values strictly inside the range succeed
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(5), exclusiveRange.convert("5"));

        // -----------------------------------------------------------------
        // 8. Boundary values now cause an exception because the range is exclusive
        // -----------------------------------------------------------------
        try {
            exclusiveRange.convert("1");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("1"));
        }

        try {
            exclusiveRange.convert("10");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("10"));
        }
    }
}
