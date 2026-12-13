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
        // Arrange – a mock item converter that upper‑cases the input string
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("a")).thenReturn("A");
        Mockito.when(itemConverter.convert("b")).thenReturn("B");
        Mockito.when(itemConverter.convert("c")).thenReturn("C");

        // Act – create the array converter for String[] and convert a CSV string
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        String[] result = arrayConverter.convert("a,b,c");

        // Assert – the result array contains the converted items in order
        assertArrayEquals(new String[] { "A", "B", "C" }, result);

        // Verify that the item converter was invoked exactly once for each element
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");
        Mockito.verifyNoMoreInteractions(itemConverter);
    }
}
