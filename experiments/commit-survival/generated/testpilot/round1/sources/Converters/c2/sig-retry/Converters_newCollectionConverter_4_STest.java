package io.smallrye.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

// In newer versions of SmallRye Config the Converter interface lives in the
// `io.smallrye.config` package (not in `io.smallrye.config.spi`).  Adjust the import
// accordingly so the test compiles against the version that is available in the
// execution environment.
import io.smallrye.config.Converter;

public class Converters_newCollectionConverter_4_STest {

    @Test
    public void testNewCollectionConverter() {
        // Item converter: trim the string and parse an Integer
        Converter<Integer> itemConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                if (value == null) {
                    return null;
                }
                return Integer.valueOf(value.trim());
            }
        };

        // Collection factory: create an ArrayList with the expected size
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // Obtain the collection converter from Converters
        Converter<List<Integer>> collectionConverter = Converters.newCollectionConverter(itemConverter, collectionFactory);

        // 1. Normal conversion – comma‑separated values with whitespace
        List<Integer> result = collectionConverter.convert(" 1 , 2 ,3 ");
        assertEquals(Arrays.asList(1, 2, 3), result);

        // 2. Empty string should yield an empty collection (not null)
        List<Integer> empty = collectionConverter.convert("");
        assertNotNull(empty);
        assertTrue(empty.isEmpty());

        // 3. Null input should propagate as null (the contract of the underlying Converter)
        assertNull(collectionConverter.convert(null));

        // 4. Verify that the collection returned is the type produced by the factory
        assertTrue(result instanceof ArrayList);
    }
}
