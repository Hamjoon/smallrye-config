package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.function.IntFunction;
import org.mockito.Mockito;

public class Converters_newCollectionConverter_4_SBTest {

    @Test
    public void testNewCollectionConverter() {
        // Mock an item converter that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("10")).thenReturn(10);
        Mockito.when(itemConverter.convert("20")).thenReturn(20);
        Mockito.when(itemConverter.convert("30")).thenReturn(30);

        // Collection factory that creates an ArrayList with the expected size
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter from Converters
        Converter<List<Integer>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // Perform conversion on a comma‑separated string
        List<Integer> result = collectionConverter.convert("10,20,30");

        // Verify the resulting collection
        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(10), result.get(0));
        assertEquals(Integer.valueOf(20), result.get(1));
        assertEquals(Integer.valueOf(30), result.get(2));

        // Verify that the item converter was invoked for each element
        Mockito.verify(itemConverter).convert("10");
        Mockito.verify(itemConverter).convert("20");
        Mockito.verify(itemConverter).convert("30");
        // No extra interactions
        Mockito.verifyNoMoreInteractions(itemConverter);
    }
}
