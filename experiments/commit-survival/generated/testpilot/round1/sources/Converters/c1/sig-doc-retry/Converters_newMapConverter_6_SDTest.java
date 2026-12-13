package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_SDTest {

    @Test
    public void testNewMapConverter() {
        // simple key and value converters
        Converter<String> keyConverter = s -> s;                     // identity for keys
        Converter<Integer> valueConverter = Integer::valueOf;       // parse int for values

        // map factory that respects the expected size hint
        IntFunction<Map<String, Integer>> mapFactory = size -> new LinkedHashMap<>(size);

        // obtain the map converter
        Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // normal conversion
        Map<String, Integer> map = mapConverter.convert("a=1;b=2");
        assertEquals("Map should contain two entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // conversion of an empty string should yield an empty map
        Map<String, Integer> empty = mapConverter.convert("");
        assertTrue("Empty input must produce an empty map", empty.isEmpty());

        // passing a null mapFactory must fail with NPE (as required by the API contract)
        try {
            Converters.newMapConverter(keyConverter, valueConverter, null);
            fail("Expected NullPointerException when mapFactory is null");
        } catch (NullPointerException e) {
            // the message should mention the mapFactory argument
            assertThat(e.getMessage(), Matchers.containsString("mapFactory"));
        }
    }
}
