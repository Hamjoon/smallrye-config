package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;
import java.util.Iterator;

/**
 * Tests the {@code KeyMap#find(Iterable<String>)} method.
 * The test verifies that the {@code find(Iterable)} implementation
 * correctly delegates to {@code find(Iterator)} and returns the
 * value produced by that delegate.
 */
public class KeyMap_find_16_SBTest {

    @Test
    public void testFind() {
        // Create a mock of the final KeyMap class that calls real methods by default.
        // This allows us to test the real implementation of find(Iterable)
        // while stubbing the delegated find(Iterator) method.
        @SuppressWarnings("unchecked")
        KeyMap<String> map = Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a mock sub‑map that the delegated find(Iterator) will return.
        @SuppressWarnings("unchecked")
        KeyMap<String> expectedSubMap = (KeyMap<String>) Mockito.mock(KeyMap.class);

        // Stub the find(Iterator) method to return the mock sub‑map.
        Mockito.when(map.find(Mockito.any(Iterator.class))).thenReturn(expectedSubMap);

        // Define an Iterable of keys to pass to find(Iterable).
        List<String> keys = Arrays.asList("section", "subsection");

        // Invoke the method under test.
        KeyMap<String> actual = map.find(keys);

        // Verify that the result is exactly the stubbed sub‑map.
        assertSame(
                "find(Iterable) should delegate to find(Iterator) and return its result",
                expectedSubMap,
                actual
        );

        // Verify that the delegated method was called exactly once.
        Mockito.verify(map, Mockito.times(1)).find(Mockito.any(Iterator.class));
    }
}
