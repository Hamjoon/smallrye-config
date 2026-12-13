package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_newArrayConverter_5_SBDTest {

    @Test
    public void testNewArrayConverter() {
        // ----- Successful conversion -----
        // Mock an item converter that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("1")).thenReturn(1);
        Mockito.when(itemConverter.convert("2")).thenReturn(2);
        Mockito.when(itemConverter.convert("3")).thenReturn(3);

        // Obtain an array converter for int[]
        Converter<int[]> arrayConverter = Converters.newArrayConverter(itemConverter, int[].class);

        // Convert a comma‑separated string
        int[] result = arrayConverter.convert("1,2,3");

        // Verify the resulting array
        assertArrayEquals(new int[] { 1, 2, 3 }, result);

        // ----- Invalid (non‑array) type handling -----
        try {
            Converters.newArrayConverter(itemConverter, String.class);
            fail("Expected IllegalArgumentException for non‑array type");
        } catch (IllegalArgumentException e) {
            // The message should contain the class name we passed
            assertThat(e.getMessage(), Matchers.containsString(String.class.getName()));
        }
    }
}
