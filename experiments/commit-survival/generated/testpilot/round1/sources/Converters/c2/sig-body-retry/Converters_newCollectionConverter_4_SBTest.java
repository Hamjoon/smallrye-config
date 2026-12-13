package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_newCollectionConverter_4_SBTest {

    @Test
    public void testNewCollectionConverter() {
        // Mock a Converter that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(((String) invocation.getArgument(0)).trim()));

        // Capture the size argument passed to the collection factory
        final int[] factorySize = new int[1];
        IntFunction<List<Integer>> collectionFactory = size -> {
            factorySize[0] = size;
            // create a mutable list with the expected initial capacity
            return new ArrayList<>(size);
        };

        // Create the collection converter
        Converter<List<Integer>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // Input string to be converted
        String input = "10, 20,30";

        // Perform conversion
        List<Integer> result = collectionConverter.convert(input);

        // Verify the collection content
        assertThat(result, is(instanceOf(ArrayList.class)));
        assertThat(result, contains(10, 20, 30));

        // Verify that the item converter was called exactly once per element with trimmed values
        Mockito.verify(itemConverter, Mockito.times(1)).convert("10");
        Mockito.verify(itemConverter, Mockito.times(1)).convert("20");
        Mockito.verify(itemConverter, Mockito.times(1)).convert("30");

        // Verify that the collection factory received the correct size (3 elements)
        assertEquals(3, factorySize[0]);
    }
}
