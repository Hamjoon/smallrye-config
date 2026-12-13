package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.function.BiFunction;
import static org.mockito.Mockito.*;

public class KeyMap_map_29_STest {

    @Test
    public void testMap() {
        // ----- arrange -------------------------------------------------------
        // original map with Integer values (stored as Object to satisfy the stubbed signature)
        KeyMap<Object> original = new KeyMap<>();
        original.put("one", 1);
        original.put("two", 2);
        original.put("three", 3);

        // parameter that must be supplied to the conversion function
        String prefix = "num-";

        // mock BiFunction to verify that the supplied parameter is used for every entry
        @SuppressWarnings("unchecked")
        BiFunction<String, Object, String> conversion = mock(BiFunction.class);
        // stub: return the prefix concatenated with the integer value
        when(conversion.apply(anyString(), any())).thenAnswer(invocation -> {
            String p = invocation.getArgument(0);
            Object v = invocation.getArgument(1);
            return p + v;
        });

        // ----- act -----------------------------------------------------------
        KeyMap<String> mapped = original.map(prefix, conversion);

        // ----- assert --------------------------------------------------------
        // a new KeyMap instance must be returned
        assertNotSame("map should return a new KeyMap instance", original, mapped);
        // original map must stay unchanged
        assertEquals("original map size should stay the same", 3, original.size());
        // mapped map must have the same number of entries
        assertEquals("mapped map should have same size as original", 3, mapped.size());

        // each entry must be transformed using the supplied prefix
        assertThat(mapped.get("one"), is("num-1"));
        assertThat(mapped.get("two"), is("num-2"));
        assertThat(mapped.get("three"), is("num-3"));

        // conversion must have been called exactly once per entry with the given param
        verify(conversion, times(1)).apply(prefix, 1);
        verify(conversion, times(1)).apply(prefix, 2);
        verify(conversion, times(1)).apply(prefix, 3);
        verifyNoMoreInteractions(conversion);
    }
}
