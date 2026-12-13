package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_SDTest {

    @Test
    public void testNewArrayConverter() {
        // Mock an item converter that converts single strings to Integer values.
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("a")).thenReturn(1);
        Mockito.when(itemConverter.convert("b")).thenReturn(2);
        Mockito.when(itemConverter.convert("c")).thenReturn(3);
        Mockito.when(itemConverter.convert(" ")).thenReturn(null); // for empty token handling

        // Create an array converter for Integer[] using the mocked item converter.
        Converter<Integer[]> arrayConverter = Converters.newArrayConverter(itemConverter, Integer[].class);

        // Normal case: comma‑separated values.
        Integer[] result = arrayConverter.convert("a,b,c");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result);

        // Verify that the item converter was invoked for each token.
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");

        // Edge case: empty string should yield an empty array (not null).
        Integer[] empty = arrayConverter.convert("");
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // Edge case: whitespace around tokens should be trimmed.
        Integer[] spaced = arrayConverter.convert(" a , b , c ");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, spaced);
    }
}
