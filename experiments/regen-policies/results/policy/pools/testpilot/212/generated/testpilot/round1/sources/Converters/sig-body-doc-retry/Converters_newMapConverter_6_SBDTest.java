package io.smallrye.config;

import io.smallrye.config.Converter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsMapWithSize.aMapWithSize;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_SBDTest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        // simple key converter: identity (trimmed)
        Converter<String> keyConverter = (String s) -> s.trim();

        // simple value converter: parse integer
        Converter<Integer> valueConverter = (String s) -> Integer.valueOf(s.trim());

        // spy on a map factory so we can verify the expected initial capacity
        @SuppressWarnings("unchecked")
        IntFunction<Map<String, Integer>> mapFactory = Mockito.mock(IntFunction.class);
        Mockito.when(mapFactory.apply(Mockito.anyInt()))
                .thenAnswer(invocation -> {
                    int capacity = invocation.getArgument(0);
                    // LinkedHashMap respects the initial capacity argument
                    return new LinkedHashMap<>(capacity);
                });

        // obtain the map converter under test
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- act -----------------------------------------------------------
        String input = "foo=10; bar=20";
        Map<String, Integer> result = mapConverter.convert(input);

        // ----- assert --------------------------------------------------------
        // verify the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertThat(result, aMapWithSize(2));
        assertEquals(Integer.valueOf(10), result.get("foo"));
        assertEquals(Integer.valueOf(20), result.get("bar"));

        // verify that the factory was called with the correct initial size (2 entries)
        Mockito.verify(mapFactory, Mockito.times(1)).apply(2);
    }
}
