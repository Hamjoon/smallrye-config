package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import java.util.function.IntFunction;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link Converters#newCollectionConverter(Converter, IntFunction)}.
 */
public class Converters_newCollectionConverter_4_STest {

    @Test
    public void testNewCollectionConverter() {
        // ----- arrange ---------------------------------------------------------
        // Mock an item converter that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = mock(Converter.class);
        when(itemConverter.convert(anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            return Integer.valueOf(arg);
        });

        // Capture the size argument passed to the collection factory
        AtomicInteger factorySize = new AtomicInteger(-1);
        IntFunction<List<Integer>> collectionFactory = size -> {
            factorySize.set(size);
            // Use the size as the initial capacity (ArrayList supports this)
            return new ArrayList<>(size);
        };

        // Obtain the collection converter under test
        Converter<Collection<Integer>> collectionConverter =
                Converters.newCollectionConverter(itemConverter, collectionFactory);

        // ----- act -------------------------------------------------------------
        // Convert a comma‑separated string
        String input = "10,20,30";
        Collection<Integer> result = collectionConverter.convert(input);

        // ----- assert ----------------------------------------------------------
        // Verify that the factory was called with the correct size (3 items)
        assertEquals("Factory should be called with size 3", 3, factorySize.get());

        // Verify that the result is a collection of the expected size and contents
        assertThat(result, is(instanceOf(List.class)));
        assertThat(result, hasSize(3));
        assertThat(result, contains(10, 20, 30));

        // Verify that the item converter was invoked exactly three times with the right arguments
        verify(itemConverter, times(1)).convert("10");
        verify(itemConverter, times(1)).convert("20");
        verify(itemConverter, times(1)).convert("30");
        verifyNoMoreInteractions(itemConverter);

        // ----- additional edge case (empty string) ----------------------------
        // Reset the captured size
        factorySize.set(-1);
        Collection<Integer> emptyResult = collectionConverter.convert("");
        // For an empty string the factory should be called with size 0 and result be empty
        assertEquals("Factory should be called with size 0 for empty input", 0, factorySize.get());
        assertThat(emptyResult, is(empty()));
    }
}
