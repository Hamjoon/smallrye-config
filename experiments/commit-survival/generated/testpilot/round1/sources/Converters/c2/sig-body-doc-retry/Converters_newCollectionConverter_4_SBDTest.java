package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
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
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Collection factory: creates an ArrayList with the expected size
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter
        Converter<List<Integer>> listConverter = Converters.newCollectionConverter(intConverter, listFactory);

        // Normal conversion
        List<Integer> result = listConverter.convert("10,20,30");
        assertEquals(Arrays.asList(10, 20, 30), result);

        // Empty string should yield an empty collection
        List<Integer> empty = listConverter.convert("");
        assertTrue(empty.isEmpty());

        // Whitespace around items should be ignored (trimmed)
        List<Integer> ws = listConverter.convert(" 4 , 5 ,6 ");
        assertEquals(Arrays.asList(4, 5, 6), ws);

        // Null itemConverter must cause NPE
        try {
            Converters.newCollectionConverter(null, listFactory);
            fail("Expected NullPointerException for null itemConverter");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null collectionFactory must cause NPE
        try {
            Converters.newCollectionConverter(intConverter, null);
            fail("Expected NullPointerException for null collectionFactory");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
