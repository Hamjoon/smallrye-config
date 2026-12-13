package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class Converters_newMapConverter_6_SBTest {

    @Test
    public void testNewMapConverter() {
        // key converter: turn the string key to upper‑case
        Converter<String> keyConverter = s -> s.toUpperCase();

        // value converter: parse an integer
        Converter<Integer> valueConverter = Integer::valueOf;

        // map factory: create a HashMap with the expected size
        IntFunction<Map<String, Integer>> mapFactory = HashMap::new;

        // obtain the map converter
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // normal conversion
        String input = "a=1,b=2,c=3";
        Map<String, Integer> result = mapConverter.convert(input);
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(1), result.get("A"));
        assertEquals(Integer.valueOf(2), result.get("B"));
        assertEquals(Integer.valueOf(3), result.get("C"));

        // empty input should yield an empty map (not null)
        Map<String, Integer> emptyResult = mapConverter.convert("");
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        // null input should propagate null (as per typical Converter contract)
        assertNull(mapConverter.convert(null));
    }
}
