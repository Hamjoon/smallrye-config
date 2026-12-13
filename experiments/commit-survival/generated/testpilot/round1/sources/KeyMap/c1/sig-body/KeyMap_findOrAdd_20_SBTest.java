package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#findOrAdd(java.util.Iterator)}.
 */
public class KeyMap_findOrAdd_20_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a real‑method mock for the root map and the intermediate maps.
        @SuppressWarnings("unchecked")
        KeyMap<Object> root = (KeyMap<Object>) Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);
        @SuppressWarnings("unchecked")
        KeyMap<Object> next = (KeyMap<Object>) Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);
        @SuppressWarnings("unchecked")
        KeyMap<Object> finalMap = (KeyMap<Object>) Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);

        // Stub the navigation: root -> "a" -> next, next -> "b" -> finalMap
        Mockito.when(root.getNext("a")).thenReturn(next);
        Mockito.when(next.getNext("b")).thenReturn(finalMap);

        // Prepare an iterator that supplies the two path segments.
        Iterator<String> iter = Arrays.asList("a", "b").iterator();

        // Invoke the method under test.
        KeyMap<Object> result = root.findOrAdd(iter);

        // The result should be the deepest map (finalMap).
        assertSame("findOrAdd should return the deepest map reached", finalMap, result);

        // Verify that getNext was called with the expected segments.
        Mockito.verify(root).getNext("a");
        Mockito.verify(next).getNext("b");
        // No further navigation should happen.
        Mockito.verifyNoMoreInteractions(root, next, finalMap);
    }
}
