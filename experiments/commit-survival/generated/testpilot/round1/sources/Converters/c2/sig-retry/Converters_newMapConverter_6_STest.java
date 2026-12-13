package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_newMapConverter_6_STest {

    @Test
    public void testNewMapConverter() {
        // key converter: turn the string into upper‑case
        Converter<String> keyConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value.toUpperCase();
            }
        };

        // value converter: parse an integer
        Converter<Integer> valueConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // map factory that creates a LinkedHashMap (preserves insertion order)
        IntFunction<Map<String, Integer>> mapFactory = new IntFunction<Map<String, Integer>>() {
            @Override
            public Map<String, Integer> apply(int size) {
                // size hint is ignored by LinkedHashMap, but we honour the contract
                return new LinkedHashMap<>(size);
            }
        };

        // Obtain the map converter
        Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(
                keyConverter, valueConverter, mapFactory);

        // Convert a simple CSV‑style string
        Map<String, Integer> result = mapConverter.convert("a=1,b=2");

        // Verify the map content
        assertEquals("Map should contain two entries", 2, result.size());
        assertEquals(Integer.valueOf(1), result.get("A"));
        assertEquals(Integer.valueOf(2), result.get("B"));

        // Verify that the map produced is the one from our factory
        assertTrue("Map should be a LinkedHashMap", result instanceof LinkedHashMap);
    }
}
