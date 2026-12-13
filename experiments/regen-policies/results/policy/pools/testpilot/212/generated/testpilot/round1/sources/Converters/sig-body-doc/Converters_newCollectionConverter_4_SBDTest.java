package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_newCollectionConverter_4_SBDTest {

    @Test
    public void testNewCollectionConverter() {
        // Item converter: String -> Integer
        Converter<Integer> itemConverter = Integer::valueOf;

        // Collection factory: creates an ArrayList with the expected size
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter
        Converter<List<Integer>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // Normal conversion
        List<Integer> result = collectionConverter.convert("10,20,30");
        assertEquals(Arrays.asList(10, 20, 30), result);

        // Empty string should yield an empty collection
        List<Integer> emptyResult = collectionConverter.convert("");
        assertTrue(emptyResult.isEmpty());

        // Null arguments must cause NPE
        try {
            Converters.newCollectionConverter(null, collectionFactory);
            fail("Expected NullPointerException for null itemConverter");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            Converters.newCollectionConverter(itemConverter, null);
            fail("Expected NullPointerException for null collectionFactory");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
