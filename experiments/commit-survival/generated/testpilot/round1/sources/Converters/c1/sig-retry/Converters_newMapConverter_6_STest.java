package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_STest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        // Mock key converter: turns the raw key string into upper‑case.
        @SuppressWarnings("unchecked")
        Converter<String> keyConverter = Mockito.mock(Converter.class);
        Mockito.when(keyConverter.convert("a")).thenReturn("A");
        Mockito.when(keyConverter.convert("b")).thenReturn("B");

        // Mock value converter: parses the raw value string into an Integer.
        @SuppressWarnings("unchecked")
        Converter<Integer> valueConverter = Mockito.mock(Converter.class);
        Mockito.when(valueConverter.convert("1")).thenReturn(1);
        Mockito.when(valueConverter.convert("2")).thenReturn(2);

        // Map factory that creates a LinkedHashMap (preserves insertion order).
        IntFunction<Map<String, Integer>> mapFactory = initialCapacity -> new LinkedHashMap<>(initialCapacity);

        // Obtain the map converter under test.
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- act -----------------------------------------------------------
        // The input string follows the conventional “key=value,key=value” format.
        String input = "a=1,b=2";
        Map<String, Integer> result = mapConverter.convert(input);

        // ----- assert --------------------------------------------------------
        // Verify that the resulting map has the expected size and contents.
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertThat(result, Matchers.hasEntry("A", 1));
        assertThat(result, Matchers.hasEntry("B", 2));

        // Verify that the map instance is the one produced by our factory.
        assertTrue("Map should be a LinkedHashMap", result instanceof LinkedHashMap);

        // Verify that the converters were invoked with the correct raw strings.
        Mockito.verify(keyConverter).convert("a");
        Mockito.verify(keyConverter).convert("b");
        Mockito.verify(valueConverter).convert("1");
        Mockito.verify(valueConverter).convert("2");
        Mockito.verifyNoMoreInteractions(keyConverter, valueConverter);
    }
}
