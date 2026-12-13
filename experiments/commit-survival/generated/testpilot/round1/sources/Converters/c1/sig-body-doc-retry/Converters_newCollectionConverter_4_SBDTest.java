package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newCollectionConverter(Converter, java.util.function.IntFunction)}.
 */
public class Converters_newCollectionConverter_4_SBDTest {

    @Test
    public void testNewCollectionConverter() {
        // ------------------------------------------------------------
        // Arrange – a mock item converter and a simple collection factory
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("1")).thenReturn(1);
        Mockito.when(itemConverter.convert("2")).thenReturn(2);
        Mockito.when(itemConverter.convert("3")).thenReturn(3);
        Mockito.when(itemConverter.convert("4")).thenReturn(4);
        Mockito.when(itemConverter.convert("5")).thenReturn(5);
        Mockito.when(itemConverter.convert(" 4 ")).thenReturn(4);
        Mockito.when(itemConverter.convert("5 ")).thenReturn(5);
        Mockito.when(itemConverter.convert(" ")).thenReturn(null); // not used, just safety

        IntFunction<ArrayList<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // ------------------------------------------------------------
        // Act – create the collection converter
        // ------------------------------------------------------------
        Converter<ArrayList<Integer>> collectionConverter =
                Converters.newCollectionConverter(itemConverter, collectionFactory);

        // ------------------------------------------------------------
        // Assert – normal comma‑separated values
        // ------------------------------------------------------------
        ArrayList<Integer> result = collectionConverter.convert("1,2,3");
        assertEquals("Expected three elements", 3, result.size());
        assertThat("Elements must be converted in order", result, Matchers.contains(1, 2, 3));

        // ------------------------------------------------------------
        // Assert – values with surrounding whitespace are trimmed
        // ------------------------------------------------------------
        ArrayList<Integer> resultWithSpaces = collectionConverter.convert(" 4 ,5 ");
        assertEquals("Expected two elements after trimming", 2, resultWithSpaces.size());
        assertThat("Whitespace should be ignored", resultWithSpaces, Matchers.contains(4, 5));

        // ------------------------------------------------------------
        // Assert – empty input yields an empty collection (not null)
        // ------------------------------------------------------------
        ArrayList<Integer> emptyResult = collectionConverter.convert("");
        assertNotNull("Empty input must return a non‑null collection", emptyResult);
        assertTrue("Collection should be empty for empty input", emptyResult.isEmpty());

        // ------------------------------------------------------------
        // Assert – null arguments to the factory method must throw NPE
        // ------------------------------------------------------------
        try {
            Converters.newCollectionConverter(null, collectionFactory);
            fail("Expected NullPointerException when itemConverter is null");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            Converters.newCollectionConverter(itemConverter, null);
            fail("Expected NullPointerException when collectionFactory is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
