package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_SBTest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> keyConverter = Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> valueConverter = Mockito.mock(Converter.class);

        // stub the key converter
        Mockito.when(keyConverter.convert("foo")).thenReturn("FOO");
        Mockito.when(keyConverter.convert("bar")).thenReturn("BAR");

        // stub the value converter
        Mockito.when(valueConverter.convert("123")).thenReturn(123);
        Mockito.when(valueConverter.convert("456")).thenReturn(456);

        // capture the size argument passed to the map factory
        final int[] capturedSize = new int[1];
        IntFunction<Map<String, Integer>> mapFactory = size -> {
            capturedSize[0] = size;
            return new LinkedHashMap<>(size);
        };

        // obtain the map converter under test
        Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- act -----------------------------------------------------------
        Map<String, Integer> result = mapConverter.convert("foo=123,bar=456");

        // ----- assert ---------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain two entries", 2, result.size());

        // order is preserved by LinkedHashMap – verify with Hamcrest matcher
        assertThat("Keys must be in the order supplied", result.keySet(),
                Matchers.contains("FOO", "BAR"));

        assertEquals(Integer.valueOf(123), result.get("FOO"));
        assertEquals(Integer.valueOf(456), result.get("BAR"));

        // the map factory must have been called with the exact number of entries
        assertEquals("Map factory should receive the expected size", 2, capturedSize[0]);

        // verify that the converters were invoked exactly as expected
        Mockito.verify(keyConverter).convert("foo");
        Mockito.verify(keyConverter).convert("bar");
        Mockito.verify(valueConverter).convert("123");
        Mockito.verify(valueConverter).convert("456");
        Mockito.verifyNoMoreInteractions(keyConverter, valueConverter);
    }
}
