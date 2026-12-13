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

public class Converters_newCollectionConverter_4_SDTest {

    @Test
    public void testNewCollectionConverter() {
        // ------------------------------------------------------------
        // 1. Verify normal conversion of a comma‑separated string
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = Mockito.mock(Converter.class);
        // Convert each token to upper‑case
        Mockito.when(itemConverter.convert(Mockito.anyString()))
               .thenAnswer(invocation -> ((String) invocation.getArgument(0)).toUpperCase());

        // Collection factory that creates an ArrayList with the expected size
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter
        Converter<List<String>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // Convert a sample CSV string
        List<String> result = collectionConverter.convert("a,b,c");

        // Verify that the item converter was invoked for each token (order matters)
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");

        // Assert the resulting collection
        assertNotNull("Resulting collection must not be null", result);
        assertThat(result, is(instanceOf(ArrayList.class)));
        assertThat(result, contains("A", "B", "C"));
        assertEquals(3, result.size());

        // ------------------------------------------------------------
        // 2. Verify conversion of an empty string yields an empty collection
        // ------------------------------------------------------------
        List<String> emptyResult = collectionConverter.convert("");
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        // ------------------------------------------------------------
        // 3. Verify that passing null arguments results in NPE
        // ------------------------------------------------------------
        try {
            Converters.newCollectionConverter(null, collectionFactory);
            fail("Expected NullPointerException when itemConverter is null");
        } catch (NullPointerException expected) {
            // expected – message is not asserted to keep the test robust across versions
        }

        try {
            Converters.newCollectionConverter(itemConverter, null);
            fail("Expected NullPointerException when collectionFactory is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
