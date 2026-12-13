package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newCollectionConverter(Converter, IntFunction)}.
 */
public class Converters_newCollectionConverter_4_SDTest {

    @Test
    public void testNewCollectionConverter() {
        // ----- happy path ----------------------------------------------------
        // Mock an item converter that upper‑cases the input token
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("a")).thenReturn("A");
        Mockito.when(itemConverter.convert("b")).thenReturn("B");
        Mockito.when(itemConverter.convert("c")).thenReturn("C");

        // Collection factory that creates an ArrayList sized to the expected number of elements
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter
        Converter<List<String>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // Convert a comma‑separated string
        List<String> result = collectionConverter.convert("a,b,c");

        // Verify the collection content and order
        assertEquals(3, result.size());
        assertThat(result, Matchers.contains("A", "B", "C"));

        // Converting an empty string should yield an empty collection (no items, no NPE)
        List<String> emptyResult = collectionConverter.convert("");
        assertTrue(emptyResult.isEmpty());

        // ----- null‑argument validation ---------------------------------------
        // itemConverter null
        try {
            Converters.newCollectionConverter(null, collectionFactory);
            fail("Expected NullPointerException for null itemConverter");
        } catch (NullPointerException expected) {
            // expected
        }

        // collectionFactory null
        try {
            Converters.newCollectionConverter(itemConverter, null);
            fail("Expected NullPointerException for null collectionFactory");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
