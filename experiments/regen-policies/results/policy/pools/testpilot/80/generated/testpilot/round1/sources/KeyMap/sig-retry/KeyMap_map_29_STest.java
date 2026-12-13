package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction)}.
 */
public class KeyMap_map_29_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with a few entries
        KeyMap<Integer> original = new KeyMap<>();
        original.put("a", Integer.valueOf(1));
        original.put("b", Integer.valueOf(2));
        original.put("c", Integer.valueOf(3));

        // Parameter that will be passed to the conversion function
        String prefix = "val-";

        // Create a mock BiFunction to verify interaction and control return values
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, String> conversion = (BiFunction<String, Integer, String>) Mockito.mock(BiFunction.class);

        // Stub the mock to return predictable transformed values
        Mockito.when(conversion.apply(prefix, 1)).thenReturn("val-1");
        Mockito.when(conversion.apply(prefix, 2)).thenReturn("val-2");
        Mockito.when(conversion.apply(prefix, 3)).thenReturn("val-3");

        // Act: invoke the map method
        KeyMap<String> mapped = original.map(prefix, conversion);

        // Assert: the returned KeyMap contains the same keys with transformed values
        assertNotNull("Mapped KeyMap must not be null", mapped);
        assertEquals("Mapped KeyMap must have the same size as original", original.size(), mapped.size());

        assertThat(mapped.keySet(), Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals("val-1", mapped.get("a"));
        assertEquals("val-2", mapped.get("b"));
        assertEquals("val-3", mapped.get("c"));

        // Verify that the original map is unchanged
        assertEquals(Integer.valueOf(1), original.get("a"));
        assertEquals(Integer.valueOf(2), original.get("b"));
        assertEquals(Integer.valueOf(3), original.get("c"));

        // Verify that the conversion function was called exactly once per entry with the correct parameters
        Mockito.verify(conversion, Mockito.times(1)).apply(prefix, 1);
        Mockito.verify(conversion, Mockito.times(1)).apply(prefix, 2);
        Mockito.verify(conversion, Mockito.times(1)).apply(prefix, 3);
        Mockito.verifyNoMoreInteractions(conversion);
    }
}
