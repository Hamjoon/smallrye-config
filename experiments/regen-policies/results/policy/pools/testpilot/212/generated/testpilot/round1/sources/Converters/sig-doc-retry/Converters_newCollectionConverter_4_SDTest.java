package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newCollectionConverter(Converter, java.util.function.IntFunction)}.
 */
public class Converters_newCollectionConverter_4_SDTest {

    @Test
    public void testNewCollectionConverter() {
        // -----------------------------------------------------------------
        // 1. Verify that null arguments are rejected with NPE
        // -----------------------------------------------------------------
        try {
            Converters.newCollectionConverter(null, ArrayList::new);
            fail("Expected NullPointerException for null itemConverter");
        } catch (NullPointerException e) {
            // The exact message is defined in ConfigMessages; we only assert that an NPE is thrown.
        }

        try {
            Converters.newCollectionConverter(s -> s, null);
            fail("Expected NullPointerException for null collectionFactory");
        } catch (NullPointerException e) {
            // Expected
        }

        // -----------------------------------------------------------------
        // 2. Verify normal conversion behaviour
        // -----------------------------------------------------------------
        // Item converter: trim the string and parse an Integer
        Converter<Integer> intConverter = s -> Integer.valueOf(s.trim());

        // Collection factory that asserts the expected size (3) and creates an ArrayList
        IntFunction<List<Integer>> factory = size -> {
            assertEquals("Factory should be called with the number of items", 3, size);
            return new ArrayList<>(size);
        };

        // Build the collection converter
        Converter<List<Integer>> collectionConverter = Converters.newCollectionConverter(intConverter, factory);

        // Convert a comma‑separated string
        List<Integer> result = collectionConverter.convert(" 1 ,2, 3 ");

        // Verify the resulting collection
        assertThat("Resulting collection should contain the parsed integers in order",
                result, Matchers.contains(1, 2, 3));
        assertEquals("Resulting collection size should be 3", 3, result.size());

        // -----------------------------------------------------------------
        // 3. Verify that the returned collection type matches the factory type
        // -----------------------------------------------------------------
        assertTrue("Result should be an instance of List", result instanceof List);
        assertTrue("Result should be an ArrayList", result.getClass() == ArrayList.class);
    }
}
