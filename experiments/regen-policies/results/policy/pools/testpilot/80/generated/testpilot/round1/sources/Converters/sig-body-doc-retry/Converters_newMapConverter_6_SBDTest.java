package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_newMapConverter_6_SBDTest {

    @Test
    public void testNewMapConverter() {
        // ----- Normal conversion -----
        // key converter: parses an integer
        Converter<Integer> keyConverter = s -> Integer.valueOf(s);
        // value converter: upper‑cases the string
        Converter<String> valueConverter = s -> s.toUpperCase();

        // map factory that respects the expected size hint
        IntFunction<Map<Integer, String>> mapFactory = size -> new HashMap<>(size);

        // obtain the map converter
        Converter<Map<Integer, String>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // perform conversion
        Map<Integer, String> result = mapConverter.convert("1=one;2=two");

        // verify the map content
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("ONE", result.get(1));
        assertEquals("TWO", result.get(2));

        // ----- Null mapFactory should cause NPE -----
        try {
            Converters.newMapConverter(keyConverter, valueConverter, null);
            fail("Expected NullPointerException when mapFactory is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
