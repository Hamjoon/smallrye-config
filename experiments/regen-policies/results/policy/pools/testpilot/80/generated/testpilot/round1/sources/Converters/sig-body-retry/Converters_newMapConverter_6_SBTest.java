package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class Converters_newMapConverter_6_SBTest {

    @Test
    public void testNewMapConverter() {
        // Mock a key converter that parses an integer from a string
        @SuppressWarnings("unchecked")
        Converter<Integer> keyConverter = mock(Converter.class);
        when(keyConverter.convert(anyString())).thenAnswer(invocation ->
                Integer.valueOf(invocation.getArgument(0, String.class)));

        // Mock a value converter that parses a boolean from a string
        @SuppressWarnings("unchecked")
        Converter<Boolean> valueConverter = mock(Converter.class);
        when(valueConverter.convert(anyString())).thenAnswer(invocation ->
                Boolean.valueOf(invocation.getArgument(0, String.class)));

        // Mock a map factory that creates a LinkedHashMap sized to the expected number of entries
        @SuppressWarnings("unchecked")
        IntFunction<Map<Integer, Boolean>> mapFactory = mock(IntFunction.class);
        when(mapFactory.apply(anyInt())).thenAnswer(invocation -> {
            int size = invocation.getArgument(0, Integer.class);
            return new LinkedHashMap<>(size);
        });

        // Obtain the map converter under test
        Converter<Map<Integer, Boolean>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // Convert a well‑formed map string
        String input = "1=true,2=false,3=true";
        Map<Integer, Boolean> result = mapConverter.convert(input);

        // Verify that the map contains the expected entries and order
        assertThat(result, aMapWithSize(3));
        assertThat(result.keySet(), contains(1, 2, 3));
        assertThat(result, hasEntry(1, true));
        assertThat(result, hasEntry(2, false));
        assertThat(result, hasEntry(3, true));

        // Verify that the key and value converters were invoked for each token
        verify(keyConverter, times(3)).convert(anyString());
        verify(valueConverter, times(3)).convert(anyString());

        // Verify that the map factory was called with the correct size (3 entries)
        verify(mapFactory, times(1)).apply(eq(3));
    }
}
