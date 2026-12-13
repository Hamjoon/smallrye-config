package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import static org.junit.Assert.assertEquals;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link Converters#newCollectionConverter(Converter, IntFunction)}.
 */
public class Converters_newCollectionConverter_4_SBTest {

    @Test
    public void testNewCollectionConverter() {
        // ----- arrange -------------------------------------------------------
        // a simple item converter that parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = Mockito.spy(new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        });

        // a collection factory that creates an ArrayList sized to the expected number of elements
        @SuppressWarnings("unchecked")
        IntFunction<List<Integer>> collectionFactory = Mockito.spy(new IntFunction<List<Integer>>() {
            @Override
            public List<Integer> apply(int size) {
                return new ArrayList<>(size);
            }
        });

        // the collection converter under test
        Converter<List<Integer>> collectionConverter =
                Converters.newCollectionConverter(itemConverter, collectionFactory);

        // ----- act -----------------------------------------------------------
        List<Integer> result = collectionConverter.convert("10,20,30");

        // ----- assert --------------------------------------------------------
        // the resulting collection must contain the three parsed integers
        assertEquals(3, result.size());
        assertThat(result, contains(10, 20, 30));

        // the factory must have been called with the correct size (3)
        verify(collectionFactory, times(1)).apply(3);

        // the item converter must have been invoked once per element
        verify(itemConverter, times(3)).convert(Mockito.anyString());
    }
}
