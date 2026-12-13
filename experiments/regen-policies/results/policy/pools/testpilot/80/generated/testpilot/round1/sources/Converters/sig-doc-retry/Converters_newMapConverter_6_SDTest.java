package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class Converters_newMapConverter_6_SDTest {

    @Test
    public void testNewMapConverter() {
        // key converter – just returns the trimmed string
        Converter<String> keyConverter = (String s) -> s.trim();

        // value converter – parses an integer from the trimmed string
        Converter<Integer> valueConverter = (String s) -> Integer.valueOf(s.trim());

        // map factory – creates a HashMap with the expected initial capacity
        IntFunction<Map<String, Integer>> mapFactory = (int size) -> new HashMap<>(size);

        // Obtain the map converter
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // Normal conversion
        String input = "alpha=1; beta =  42 ;gamma=  7";
        Map<String, Integer> result = mapConverter.convert(input);

        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain three entries", 3, result.size());
        assertEquals(Integer.valueOf(1), result.get("alpha"));
        assertEquals(Integer.valueOf(42), result.get("beta"));
        assertEquals(Integer.valueOf(7), result.get("gamma"));

        // Empty input should yield an empty map (but not null)
        Map<String, Integer> emptyResult = mapConverter.convert("");
        assertNotNull("Empty conversion must return a non‑null map", emptyResult);
        assertTrue("Map should be empty for empty input", emptyResult.isEmpty());

        // Verify that the supplied mapFactory is actually used:
        // we create a mapFactory that records the requested size.
        final int[] requestedSize = new int[1];
        IntFunction<Map<String, Integer>> spyingFactory = (int size) -> {
            requestedSize[0] = size;
            return new HashMap<>(size);
        };
        Converter<Map<String, Integer>> spyingConverter =
                Converters.newMapConverter(keyConverter, valueConverter, spyingFactory);
        spyingConverter.convert("x=9;y=10");
        // The factory should have been called with the number of entries (2)
        assertEquals("Map factory should be called with the number of parsed entries",
                2, requestedSize[0]);
    }
}
