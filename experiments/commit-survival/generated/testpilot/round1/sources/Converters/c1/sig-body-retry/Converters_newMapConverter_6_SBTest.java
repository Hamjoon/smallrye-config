package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_SBTest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        // simple key converter: parse an integer
        Converter<Integer> keyConverter = Integer::valueOf;

        // simple value converter: upper‑case the string
        Converter<String> valueConverter = s -> s.toUpperCase();

        // a mock map factory so we can verify the expected size is passed
        @SuppressWarnings("unchecked")
        IntFunction<Map<Integer, String>> mapFactory = Mockito.mock(IntFunction.class);
        Mockito.when(mapFactory.apply(Mockito.anyInt()))
               .thenAnswer(invocation -> new LinkedHashMap<Integer, String>());

        // obtain the map converter under test
        Converter<Map<Integer, String>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- act -----------------------------------------------------------
        // the expected format for the map converter is "k1=v1,k2=v2,…"
        String input = "1=one,2=two";
        Map<Integer, String> result = mapConverter.convert(input);

        // ----- assert ---------------------------------------------------------
        // verify that the mock factory was called with the correct initial capacity
        Mockito.verify(mapFactory).apply(2);

        // the map should preserve insertion order (LinkedHashMap) and contain the converted entries
        assertNotNull(result);
        assertThat(result, aMapWithSize(2));
        assertEquals("ONE", result.get(1));
        assertEquals("TWO", result.get(2));

        // also ensure the map is a LinkedHashMap (order preserving)
        assertTrue(result instanceof LinkedHashMap);
        // order check
        assertThat(result.keySet(), contains(1, 2));
    }
}
