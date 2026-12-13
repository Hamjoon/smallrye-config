package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public class Converters_newCollectionConverter_4_STest {

    @Test
    public void testNewCollectionConverter() {
        // Mock an item converter that upper‑cases the input string
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert(Mockito.anyString()))
               .thenAnswer(invocation -> ((String) invocation.getArgument(0)).toUpperCase());

        // Collection factory that creates an ArrayList with the expected size
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter
        Converter<List<String>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // ---- Normal comma‑separated input ----
        String input = "foo, bar ,baz";
        List<String> result = collectionConverter.convert(input);

        // Verify the resulting collection contains the expected upper‑cased elements
        assertThat(result, contains("FOO", "BAR", "BAZ"));
        // Verify the item converter was invoked exactly once per element with trimmed values
        Mockito.verify(itemConverter).convert("foo");
        Mockito.verify(itemConverter).convert("bar");
        Mockito.verify(itemConverter).convert("baz");
        Mockito.verifyNoMoreInteractions(itemConverter);

        // ---- Empty string should yield an empty collection (not null) ----
        List<String> emptyResult = collectionConverter.convert("");
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        // ---- Null input should propagate null (as per typical Converter contract) ----
        List<String> nullResult = collectionConverter.convert(null);
        assertNull(nullResult);
    }
}
