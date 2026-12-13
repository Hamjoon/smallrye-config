package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

/**
 * Tests the {@code map(P, BiFunction<P,V,V2>)} method of {@link KeyMap}.
 */
public class KeyMap_map_29_SBTest {

    @Test
    public void testMap() {
        // -----------------------------------------------------------------
        // 1. Build a source KeyMap<String> with a few entries.
        // -----------------------------------------------------------------
        KeyMap<String> source = new KeyMap<>();

        // Keys in {@link KeyMap} are themselves {@code KeyMap<String>} instances.
        // The library provides a convenient factory method {@code KeyMap.of(...)}.
        source.put(KeyMap.of("first"), "1");
        source.put(KeyMap.of("second"), "2");
        source.put(KeyMap.of("third"), "3");

        // -----------------------------------------------------------------
        // 2. Prepare a mock BiFunction that multiplies the integer value of the
        //    original string by a supplied factor (the param).
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<Integer, String, Integer> conversion = (BiFunction<Integer, String, Integer>) Mockito.mock(BiFunction.class);

        // The mock should behave like: result = param * Integer.parseInt(value)
        Mockito.when(conversion.apply(Mockito.anyInt(), Mockito.anyString()))
               .thenAnswer(invocation -> {
                   Integer factor = invocation.getArgument(0);
                   String value = invocation.getArgument(1);
                   return factor * Integer.parseInt(value);
               });

        // -----------------------------------------------------------------
        // 3. Apply the map operation with a factor of 10.
        // -----------------------------------------------------------------
        int factor = 10;
        KeyMap<Integer> mapped = source.map(factor, conversion);

        // -----------------------------------------------------------------
        // 4. Verify the resulting map contains the transformed values.
        // -----------------------------------------------------------------
        assertThat(mapped.size(), Matchers.is(3));
        assertThat(mapped.get(KeyMap.of("first")), Matchers.is(10));
        assertThat(mapped.get(KeyMap.of("second")), Matchers.is(20));
        assertThat(mapped.get(KeyMap.of("third")), Matchers.is(30));

        // -----------------------------------------------------------------
        // 5. Ensure the original map is unchanged.
        // -----------------------------------------------------------------
        assertThat(source.get(KeyMap.of("first")), Matchers.is("1"));
        assertThat(source.get(KeyMap.of("second")), Matchers.is("2"));
        assertThat(source.get(KeyMap.of("third")), Matchers.is("3"));

        // -----------------------------------------------------------------
        // 6. Verify the conversion function was invoked exactly once per entry
        //    with the correct parameters.
        // -----------------------------------------------------------------
        Mockito.verify(conversion, Mockito.times(1)).apply(factor, "1");
        Mockito.verify(conversion, Mockito.times(1)).apply(factor, "2");
        Mockito.verify(conversion, Mockito.times(1)).apply(factor, "3");
        Mockito.verifyNoMoreInteractions(conversion);
    }
}
