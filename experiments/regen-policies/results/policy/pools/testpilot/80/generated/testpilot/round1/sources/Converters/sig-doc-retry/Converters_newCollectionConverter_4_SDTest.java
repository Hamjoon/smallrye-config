package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_newCollectionConverter_4_SDTest {

    @Test
    public void testNewCollectionConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock item converter that parses an integer from a string
        @SuppressWarnings("unchecked")
        Converter<Integer> itemConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0, String.class)));

        // a collection factory that creates an ArrayList sized to the expected number of elements
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // ----- act -----------------------------------------------------------
        Converter<List<Integer>> listConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);
        assertNotNull("The returned converter must not be null", listConverter);

        List<Integer> result = listConverter.convert("10,20,30");

        // ----- assert --------------------------------------------------------
        assertEquals("The resulting list must contain three elements", 3, result.size());
        assertThat("The list must contain the expected values in order",
                result, Matchers.contains(10, 20, 30));

        // ----- negative tests ------------------------------------------------
        // null itemConverter should cause NPE
        try {
            Converters.newCollectionConverter(null, collectionFactory);
            fail("Expected NullPointerException when itemConverter is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // null collectionFactory should cause NPE
        try {
            Converters.newCollectionConverter(itemConverter, null);
            fail("Expected NullPointerException when collectionFactory is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
