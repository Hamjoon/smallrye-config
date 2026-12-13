package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#map(java.util.function.Function)}.
 */
public class KeyMap_map_30_SBTest {

    @Test
    public void testMap() {
        // Prepare a KeyMap with two entries
        KeyMap<String> original = new KeyMap<>();
        original.put("first", "one");
        original.put("second", "two");

        // Mock a conversion function that turns the String values into Integers
        @SuppressWarnings("unchecked")
        Function<String, Integer> conversion = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(conversion.apply("one")).thenReturn(1);
        Mockito.when(conversion.apply("two")).thenReturn(2);

        // Apply the map operation
        KeyMap<Integer> mapped = original.map(conversion);

        // Verify that the new map contains the converted values
        assertEquals(Integer.valueOf(1), mapped.get("first"));
        assertEquals(Integer.valueOf(2), mapped.get("second"));

        // Verify that the original map is unchanged
        assertEquals("one", original.get("first"));
        assertEquals("two", original.get("second"));

        // Verify that the conversion function was invoked exactly once per entry
        Mockito.verify(conversion).apply("one");
        Mockito.verify(conversion).apply("two");
        Mockito.verifyNoMoreInteractions(conversion);
    }
}
