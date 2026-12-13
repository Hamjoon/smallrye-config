package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsMapContaining.aMapWithSize;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converters_newMapConverter_6_SDTest {

    @Test
    public void testNewMapConverter() {
        // ----- Arrange -------------------------------------------------------
        // Simple key converter: upper‑case the key string
        Converter<String> keyConverter = s -> s.toUpperCase();

        // Simple value converter: parse an integer
        Converter<Integer> valueConverter = Integer::valueOf;

        // Mock a map factory that records the requested initial capacity
        @SuppressWarnings("unchecked")
        IntFunction<Map<String, Integer>> mapFactory = Mockito.mock(IntFunction.class);
        Mockito.when(mapFactory.apply(Mockito.anyInt()))
                .thenAnswer(invocation -> new LinkedHashMap<>());

        // Create the map converter under test
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- Act & Assert – normal conversion --------------------------------
        Map<String, Integer> result = mapConverter.convert("a=1;b=2");

        // Verify that the factory was asked for a map sized for 2 entries
        Mockito.verify(mapFactory, Mockito.times(1)).apply(2);

        // The map must contain the expected transformed keys and parsed values
        assertThat(result, aMapWithSize(2));
        assertEquals(Integer.valueOf(1), result.get("A"));
        assertEquals(Integer.valueOf(2), result.get("B"));

        // ----- Act & Assert – empty string handling ---------------------------
        Map<String, Integer> emptyResult = mapConverter.convert("");

        // Factory should be called with 0 for the empty case
        Mockito.verify(mapFactory, Mockito.times(1)).apply(0);
        assertTrue(emptyResult.isEmpty());

        // ----- Act & Assert – null mapFactory must throw NPE -----------------
        try {
            Converters.newMapConverter(keyConverter, valueConverter, null);
            fail("Expected NullPointerException when mapFactory is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
