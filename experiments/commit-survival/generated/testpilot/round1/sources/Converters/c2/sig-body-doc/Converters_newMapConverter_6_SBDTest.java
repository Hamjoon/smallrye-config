package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_newMapConverter_6_SBDTest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        // simple key converter: identity (String)
        Converter<String> keyConverter = (String s) -> s;
        // simple value converter: parse integer
        Converter<Integer> valueConverter = (String s) -> Integer.valueOf(s);

        // spy on a map factory to verify it is called with the expected size
        @SuppressWarnings("unchecked")
        IntFunction<Map<String, Integer>> mapFactory = Mockito.spy(new IntFunction<Map<String, Integer>>() {
            @Override
            public Map<String, Integer> apply(int size) {
                // use a HashMap with the supplied initial capacity
                return new HashMap<>(size);
            }
        });

        // create the map converter under test
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- act -----------------------------------------------------------
        String input = "a=1;b=2";
        Map<String, Integer> result = mapConverter.convert(input);

        // ----- assert ---------------------------------------------------------
        // verify the map contains the expected entries (order is not important)
        assertNotNull(result);
        assertThat(result, aMapWithSize(2));
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(2), result.get("b"));

        // verify that the map factory was invoked exactly once with the correct size (2 entries)
        Mockito.verify(mapFactory, Mockito.times(1)).apply(2);
    }
}
