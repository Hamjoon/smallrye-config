package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class Converters_newCollectionConverter_4_SBDTest {

    @Test
    public void testNewCollectionConverter() {
        // Mock an item converter that simply upper‑cases the input string
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("a")).thenReturn("A");
        Mockito.when(itemConverter.convert("b")).thenReturn("B");
        Mockito.when(itemConverter.convert("c")).thenReturn("C");

        // Collection factory that records the requested size
        @SuppressWarnings("unchecked")
        IntFunction<List<String>> collectionFactory = Mockito.mock(IntFunction.class);
        // When the factory is asked for a list of a given size, return a new ArrayList with that capacity
        Mockito.when(collectionFactory.apply(Mockito.anyInt()))
               .thenAnswer(invocation -> new ArrayList<>(((Integer) invocation.getArgument(0)).intValue()));

        // Obtain the collection converter
        Converter<Collection<String>> collectionConverter =
                Converters.newCollectionConverter(itemConverter, collectionFactory);

        // Convert a comma‑separated string
        Collection<String> result = collectionConverter.convert("a,b,c");

        // Verify that the collection contains the expected converted items in order
        assertThat(result, is(instanceOf(List.class)));
        assertThat(result, contains("A", "B", "C"));

        // Verify that the item converter was called for each token
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");
        Mockito.verifyNoMoreInteractions(itemConverter);

        // Verify that the collection factory was invoked with the correct size (3)
        Mockito.verify(collectionFactory).apply(3);
        Mockito.verifyNoMoreInteractions(collectionFactory);
    }
}
