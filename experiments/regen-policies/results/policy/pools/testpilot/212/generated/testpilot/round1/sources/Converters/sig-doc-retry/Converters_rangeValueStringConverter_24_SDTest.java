package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_24_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // -----------------------------------------------------------------
        // 1) Normal operation with a real delegate (Integer::valueOf)
        // -----------------------------------------------------------------
        Converter<Integer> delegate = Integer::valueOf;

        // range: [10, 20)  (min inclusive, max exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate, "10", true, "20", false);

        // values inside the range should be accepted
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // min inclusive

        // values outside the range must cause IllegalArgumentException
        try {
            rangeConverter.convert("20"); // max exclusive
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            rangeConverter.convert("5"); // below minimum
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2) Creation fails when the minimum value cannot be converted
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> mockDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // generic conversion works for any well‑formed integer string
        Mockito.when(mockDelegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf((String) invocation.getArgument(0)));
        // but "bad" cannot be parsed
        Mockito.when(mockDelegate.convert("bad"))
                .thenThrow(new NumberFormatException("bad"));

        try {
            Converters.rangeValueStringConverter(mockDelegate, "bad", true, "20", true);
            fail("Expected IllegalArgumentException because minimum value conversion fails");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 3) Creation fails when the maximum value cannot be converted
        // -----------------------------------------------------------------
        // make the mock also fail for a different bad string representing the max
        Mockito.when(mockDelegate.convert("badMax"))
                .thenThrow(new NumberFormatException("badMax"));

        try {
            Converters.rangeValueStringConverter(mockDelegate, "10", true, "badMax", true);
            fail("Expected IllegalArgumentException because maximum value conversion fails");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
