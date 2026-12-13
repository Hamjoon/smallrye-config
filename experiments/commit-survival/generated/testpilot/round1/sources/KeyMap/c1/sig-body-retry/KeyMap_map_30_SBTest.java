package io.smallrye.config;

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
        // Prepare a KeyMap whose values are themselves KeyMaps (the way the current
        // KeyMap implementation is defined in this project)
        KeyMap<KeyMap<String>> original = new KeyMap<>();

        // leaf maps that hold the actual String values
        KeyMap<String> leafFirst = new KeyMap<>();
        leafFirst.put("value", "one");
        KeyMap<String> leafSecond = new KeyMap<>();
        leafSecond.put("value", "two");

        original.put("first", leafFirst);
        original.put("second", leafSecond);

        // Mock a conversion function that turns the leaf KeyMap into an Integer
        @SuppressWarnings("unchecked")
        Function<KeyMap<String>, Integer> conversion = (Function<KeyMap<String>, Integer>) Mockito.mock(Function.class);
        Mockito.when(conversion.apply(leafFirst)).thenReturn(1);
        Mockito.when(conversion.apply(leafSecond)).thenReturn(2);

        // Apply the map operation
        KeyMap<Integer> mapped = original.map(conversion);

        // Verify that the new map contains the converted values
        assertEquals(Integer.valueOf(1), mapped.get("first"));
        assertEquals(Integer.valueOf(2), mapped.get("second"));

        // Verify that the original map is unchanged (still holds the leaf maps)
        assertSame(leafFirst, original.get("first"));
        assertSame(leafSecond, original.get("second"));
        assertEquals("one", original.get("first").get("value"));
        assertEquals("two", original.get("second").get("value"));

        // Verify that the conversion function was invoked exactly once per entry
        Mockito.verify(conversion).apply(leafFirst);
        Mockito.verify(conversion).apply(leafSecond);
        Mockito.verifyNoMoreInteractions(conversion);
    }
}
