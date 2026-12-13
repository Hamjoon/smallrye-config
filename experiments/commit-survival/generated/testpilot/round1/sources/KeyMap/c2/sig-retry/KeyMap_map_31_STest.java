package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.BiFunction;
import java.util.IdentityHashMap;

/**
 * Tests the {@code KeyMap#map(P, BiFunction<P, V, V2>, IdentityHashMap<KeyMap<V>, KeyMap<V2>>)} method.
 *
 * The original {@code KeyMap} implementation stores values of type {@code V}. In this test the
 * value type is itself a {@code KeyMap<String>}. This allows us to keep the test logic
 * (concatenating a prefix to the original string values) while satisfying the actual
 * signature of {@code KeyMap#put}.
 */
public class KeyMap_map_31_STest {

    @Test
    public void testMap() {
        // --------------------------------------------------------------------
        // 1. Prepare a source KeyMap whose values are themselves KeyMaps
        // --------------------------------------------------------------------
        KeyMap<KeyMap<String>> original = new KeyMap<>();

        // inner map for key "a"
        KeyMap<String> innerA = new KeyMap<>();
        innerA.put("value", "1");
        original.put("a", innerA);

        // inner map for key "b"
        KeyMap<String> innerB = new KeyMap<>();
        innerB.put("value", "2");
        original.put("b", innerB);

        // --------------------------------------------------------------------
        // 2. Define the parameter that will be passed to the conversion function
        // --------------------------------------------------------------------
        String param = "prefix";

        // --------------------------------------------------------------------
        // 3. Create a Mockito spy for the BiFunction conversion.
        //    It concatenates the param with each inner string value.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, KeyMap<String>, KeyMap<String>> conversion = Mockito.mock(BiFunction.class);
        Mockito.when(conversion.apply(Mockito.eq(param), Mockito.any()))
                .thenAnswer(invocation -> {
                    String p = invocation.getArgument(0);
                    @SuppressWarnings("unchecked")
                    KeyMap<String> inner = invocation.getArgument(1);
                    KeyMap<String> result = new KeyMap<>();
                    inner.forEach((k, v) -> result.put(k, p + ":" + v));
                    return result;
                });

        // --------------------------------------------------------------------
        // 4. Prepare the cache that the map method will use
        // --------------------------------------------------------------------
        IdentityHashMap<KeyMap<KeyMap<String>>, KeyMap<KeyMap<String>>> cache = new IdentityHashMap<>();

        // --------------------------------------------------------------------
        // 5. First invocation – conversion should be applied to each entry
        // --------------------------------------------------------------------
        KeyMap<KeyMap<String>> mapped1 = original.map(param, conversion, cache);

        // Verify that the inner values have been transformed correctly
        assertThat(mapped1.get("a").get("value"), Matchers.is("prefix:1"));
        assertThat(mapped1.get("b").get("value"), Matchers.is("prefix:2"));

        // The conversion function must have been called exactly twice (once per outer entry)
        Mockito.verify(conversion, Mockito.times(2)).apply(Mockito.eq(param), Mockito.any());

        // The cache must now contain the mapping from the original to the transformed map
        assertThat(cache.get(original), Matchers.sameInstance(mapped1));

        // --------------------------------------------------------------------
        // 6. Second invocation – should return the cached instance without invoking conversion again
        // --------------------------------------------------------------------
        KeyMap<KeyMap<String>> mapped2 = original.map(param, conversion, cache);
        assertThat(mapped2, Matchers.sameInstance(mapped1));

        // Ensure no additional calls to the conversion function have occurred
        Mockito.verify(conversion, Mockito.times(2)).apply(Mockito.eq(param), Mockito.any());
    }
}
