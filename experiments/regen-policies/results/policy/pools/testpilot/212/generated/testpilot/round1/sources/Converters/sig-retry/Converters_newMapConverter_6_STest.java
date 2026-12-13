package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class Converters_newMapConverter_6_STest {

    @Test
    public void testNewMapConverter() {
        // Key converter: String -> Integer
        Converter<Integer> keyConverter = Integer::valueOf;

        // Value converter: identity (String -> String)
        Converter<String> valueConverter = s -> s;

        // Capture the size argument passed to the map factory
        final int[] capturedSize = new int[1];
        IntFunction<Map<Integer, String>> mapFactory = size -> {
            capturedSize[0] = size;
            // Use a LinkedHashMap to preserve insertion order for easier assertions
            return new LinkedHashMap<>();
        };

        // Build the map converter
        Converter<Map<Integer, String>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // Input string in the expected "key=value[,key=value...]" format
        String input = "1=one,2=two";

        // Perform conversion
        Map<Integer, String> result = mapConverter.convert(input);

        // Verify that the map contains the expected entries
        assertEquals(2, result.size());
        assertEquals("one", result.get(1));
        assertEquals("two", result.get(2));

        // Verify that the map factory received the correct size argument (2 entries)
        assertEquals(2, capturedSize[0]);

        // Verify that the map implementation is the one produced by the factory
        assertTrue(result instanceof LinkedHashMap);
    }
}
