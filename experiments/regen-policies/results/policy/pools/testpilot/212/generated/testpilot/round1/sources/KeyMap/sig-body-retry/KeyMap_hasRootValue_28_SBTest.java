package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import java.util.Collections;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 */
public class KeyMap_hasRootValue_28_SBTest {

    @Test
    public void testHasRootValue() {
        // --------------------------------------------------------------------
        // 1) When the underlying find() returns a non‑null KeyMap whose
        //    hasRootValue() is true, the method must return true.
        // --------------------------------------------------------------------
        KeyMap<Object> realMap = new KeyMap<>();
        KeyMap<Object> spyMap = Mockito.spy(realMap);

        // Mock the result of find() to simulate a node that has a root value.
        @SuppressWarnings("unchecked")
        KeyMap<Object> nodeWithRoot = (KeyMap<Object>) Mockito.mock(KeyMap.class);
        Mockito.when(nodeWithRoot.hasRootValue()).thenReturn(true);
        Mockito.doReturn(nodeWithRoot).when(spyMap).find(any(Iterator.class));

        Iterable<String> anyPath = Collections.singletonList("any");
        assertTrue("Expected true when find() returns a node with root value",
                spyMap.hasRootValue(anyPath));

        // --------------------------------------------------------------------
        // 2) When find() returns null, the method must return false.
        // --------------------------------------------------------------------
        Mockito.doReturn(null).when(spyMap).find(any(Iterator.class));
        assertFalse("Expected false when find() returns null",
                spyMap.hasRootValue(anyPath));

        // --------------------------------------------------------------------
        // 3) When find() returns a non‑null node whose hasRootValue() is false,
        //    the method must also return false.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<Object> nodeWithoutRoot = (KeyMap<Object>) Mockito.mock(KeyMap.class);
        Mockito.when(nodeWithoutRoot.hasRootValue()).thenReturn(false);
        Mockito.doReturn(nodeWithoutRoot).when(spyMap).find(any(Iterator.class));

        assertFalse("Expected false when node exists but hasRootValue() is false",
                spyMap.hasRootValue(anyPath));
    }
}
