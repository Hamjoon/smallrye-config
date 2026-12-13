package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.function.IntFunction;

public class Converters_newMapConverter_6_SDTest {

    @Test
    public void testNewMapConverter() {
        // key converter: identity (String -> String)
        Converter<String> keyConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value;
            }
        };

        // value converter: parse integer
        Converter<Integer> valueConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // capture the size argument passed to the map factory
        final int[] capturedSize = new int[1];
        IntFunction<Map<String, Integer>> mapFactory = size -> {
            capturedSize[0] = size;
            return new HashMap<>(size);
        };

        // obtain the map converter
        Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(
                keyConverter, valueConverter, mapFactory);

        // convert a well‑formed string
        String input = "a=1;b=2";
        Map<String, Integer> result = mapConverter.convert(input);

        // verify the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(2), result.get("b"));

        // verify that the map factory received the correct size hint
        assertEquals("Map factory should have been called with size 2", 2, capturedSize[0]);

        // also verify that an empty string yields an empty map (size hint = 0)
        capturedSize[0] = -1; // reset
        Map<String, Integer> emptyResult = mapConverter.convert("");
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        assertEquals("Map factory should have been called with size 0 for empty input", 0, capturedSize[0]);
    }
}
