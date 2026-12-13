package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_STest {

    @Test
    public void testNewMapConverter() {
        // ----- Arrange -------------------------------------------------------
        // Mock key converter: converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> keyConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(keyConverter.convert(ArgumentMatchers.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Mock value converter: converts a String to Boolean
        @SuppressWarnings("unchecked")
        Converter<Boolean> valueConverter = (Converter<Boolean>) Mockito.mock(Converter.class);
        Mockito.when(valueConverter.convert(ArgumentMatchers.anyString()))
                .thenAnswer(invocation -> Boolean.valueOf(invocation.getArgument(0)));

        // Map factory that creates a HashMap sized to the expected number of entries
        IntFunction<Map<Integer, Boolean>> mapFactory = size -> new HashMap<>(size);

        // Build the map converter under test
        Converter<Map<Integer, Boolean>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // Input string representing two map entries
        String input = "1=true,2=false";

        // ----- Act -----------------------------------------------------------
        Map<Integer, Boolean> result = mapConverter.convert(input);

        // ----- Assert --------------------------------------------------------
        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertThat(result, Matchers.hasEntry(1, true));
        assertThat(result, Matchers.hasEntry(2, false));

        // Verify that the key and value converters were invoked the correct number of times
        Mockito.verify(keyConverter, Mockito.times(2)).convert(ArgumentMatchers.anyString());
        Mockito.verify(valueConverter, Mockito.times(2)).convert(ArgumentMatchers.anyString());

        // Verify that the map factory was used (indirectly) – the resulting map must be a HashMap
        assertTrue("Resulting map should be a HashMap", result instanceof HashMap);
    }
}
