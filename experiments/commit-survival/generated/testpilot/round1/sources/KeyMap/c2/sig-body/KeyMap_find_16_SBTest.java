package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;

/**
 * Tests the {@code KeyMap#find(Iterable<String>)} method.
 * The test verifies that the {@code find(Iterable)} implementation
 * correctly delegates to {@code find(Iterator)} and returns the
 * value produced by that delegate.
 */
public class KeyMap_find_16_SBTest {

    @Test
    public void testFind() {
        // Create a spy of a concrete KeyMap instance.
        // The concrete class is instantiated via an anonymous subclass
        // in case KeyMap is abstract.
        KeyMap<String> map = Mockito.spy(new KeyMap<String>() {});

        // Prepare a mock sub‑map that the delegated find(Iterator) will return.
        @SuppressWarnings("unchecked")
        KeyMap<String> expectedSubMap = (KeyMap<String>) Mockito.mock(KeyMap.class);

        // Stub the find(Iterator) method to return the mock sub‑map.
        Mockito.doReturn(expectedSubMap).when(map).find(Mockito.anyIterator());

        // Define an Iterable of keys to pass to find(Iterable).
        List<String> keys = Arrays.asList("section", "subsection");

        // Invoke the method under test.
        KeyMap<String> actual = map.find(keys);

        // Verify that the result is exactly the stubbed sub‑map.
        assertSame("find(Iterable) should delegate to find(Iterator) and return its result", expectedSubMap, actual);

        // Verify that the delegated method was called exactly once.
        Mockito.verify(map, Mockito.times(1)).find(Mockito.anyIterator());
    }
}
