package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newCollectionConverter(Converter, IntFunction)}.
 */
public class Converters_newCollectionConverter_4_SBTest {

    @Test
    public void testNewCollectionConverter() {
        // Mock an item converter that simply upper‑cases the incoming string
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert(Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String arg = invocation.getArgument(0);
                   return arg.toUpperCase();
               });

        // Factory that creates an ArrayList with the expected size
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);

        // Obtain the collection converter from the class under test
        Converter<List<String>> collectionConverter = Converters.newCollectionConverter(itemConverter, factory);

        // Convert a comma‑separated string
        List<String> result = collectionConverter.convert("a,b,c");

        // Verify the resulting collection contains the expected upper‑cased values
        assertThat(result, Matchers.contains("A", "B", "C"));

        // Verify that the item converter was invoked exactly three times with the correct arguments
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");
        Mockito.verifyNoMoreInteractions(itemConverter);
    }
}
