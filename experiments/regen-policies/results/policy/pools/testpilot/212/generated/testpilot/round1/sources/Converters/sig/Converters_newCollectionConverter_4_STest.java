package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class Converters_newCollectionConverter_4_STest {

    @Test
    public void testNewCollectionConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock item converter that parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert(Mockito.anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // collection factory that creates an ArrayList with the expected size
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // obtain the collection converter under test
        Converter<List<Integer>> collectionConverter =
                Converters.newCollectionConverter(itemConverter, collectionFactory);

        // ----- act -----------------------------------------------------------
        // normal comma‑separated input
        List<Integer> result = collectionConverter.convert("10,20,30");

        // ----- assert --------------------------------------------------------
        // result must be a mutable List with the expected elements
        assertThat(result, instanceOf(ArrayList.class));
        assertThat(result, contains(10, 20, 30));

        // verify that the item converter was invoked exactly three times with the trimmed tokens
        Mockito.verify(itemConverter, Mockito.times(1)).convert("10");
        Mockito.verify(itemConverter, Mockito.times(1)).convert("20");
        Mockito.verify(itemConverter, Mockito.times(1)).convert("30");
        Mockito.verifyNoMoreInteractions(itemConverter);

        // ----- additional edge cases -----------------------------------------
        // empty string should yield an empty collection (not null)
        List<Integer> emptyResult = collectionConverter.convert("");
        assertThat(emptyResult, notNullValue());
        assertThat(emptyResult, empty());

        // null input should propagate null (the contract of Converters follows this convention)
        assertNull(collectionConverter.convert(null));
    }
}
