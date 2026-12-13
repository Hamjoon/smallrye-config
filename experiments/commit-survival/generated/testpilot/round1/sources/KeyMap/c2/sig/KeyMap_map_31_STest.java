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
 */
public class KeyMap_map_31_STest {

    @Test
    public void testMap() {
        // --------------------------------------------------------------------
        // 1. Prepare a source KeyMap with a couple of entries
        // --------------------------------------------------------------------
        KeyMap<String> original = new KeyMap<>();
        original.put("a", "1");
        original.put("b", "2");

        // --------------------------------------------------------------------
        // 2. Define the parameter that will be passed to the conversion function
        // --------------------------------------------------------------------
        String param = "prefix";

        // --------------------------------------------------------------------
        // 3. Create a Mockito spy for the BiFunction conversion.
        //    It concatenates the param with the original value.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> conversion = Mockito.mock(BiFunction.class);
        Mockito.when(conversion.apply(Mockito.eq(param), Mockito.anyString()))
                .thenAnswer(invocation -> {
                    String p = invocation.getArgument(0);
                    String v = invocation.getArgument(1);
                    return p + ":" + v;
                });

        // --------------------------------------------------------------------
        // 4. Prepare the cache that the map method will use
        // --------------------------------------------------------------------
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();

        // --------------------------------------------------------------------
        // 5. First invocation – conversion should be applied to each entry
        // --------------------------------------------------------------------
        KeyMap<String> mapped1 = original.map(param, conversion, cache);

        // Verify that the values have been transformed correctly
        assertThat(mapped1.get("a"), Matchers.is("prefix:1"));
        assertThat(mapped1.get("b"), Matchers.is("prefix:2"));

        // The conversion function must have been called exactly twice (once per entry)
        Mockito.verify(conversion, Mockito.times(2)).apply(Mockito.eq(param), Mockito.anyString());

        // The cache must now contain the mapping from the original to the transformed map
        assertThat(cache.get(original), Matchers.sameInstance(mapped1));

        // --------------------------------------------------------------------
        // 6. Second invocation – should return the cached instance without invoking conversion again
        // --------------------------------------------------------------------
        KeyMap<String> mapped2 = original.map(param, conversion, cache);
        assertThat(mapped2, Matchers.sameInstance(mapped1));

        // Ensure no additional calls to the conversion function have occurred
        Mockito.verify(conversion, Mockito.times(2)).apply(Mockito.eq(param), Mockito.anyString());
    }
}
