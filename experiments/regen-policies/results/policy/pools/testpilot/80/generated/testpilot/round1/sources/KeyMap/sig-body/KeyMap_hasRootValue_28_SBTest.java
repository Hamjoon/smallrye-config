package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 */
public class KeyMap_hasRootValue_28_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a spy of a real KeyMap instance (the concrete type is irrelevant for this test)
        @SuppressWarnings("unchecked")
        KeyMap<String> spyMap = Mockito.spy(new KeyMap<>());

        // -----------------------------------------------------------------
        // Scenario 1: find() returns a non‑null KeyMap whose hasRootValue() is true
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> resultTrue = Mockito.mock(KeyMap.class);
        Mockito.when(resultTrue.hasRootValue()).thenReturn(true);
        // make the spy return this mock for any iterator
        Mockito.doReturn(resultTrue).when(spyMap).find(Mockito.<Iterator<String>>any());

        assertTrue("hasRootValue should be true when the found sub‑map reports a root value",
                spyMap.hasRootValue(Arrays.asList("some", "path")));

        // -----------------------------------------------------------------
        // Scenario 2: find() returns null → hasRootValue should be false
        // -----------------------------------------------------------------
        Mockito.doReturn(null).when(spyMap).find(Mockito.<Iterator<String>>any());

        assertFalse("hasRootValue should be false when find() returns null",
                spyMap.hasRootValue(Arrays.asList("any", "path")));

        // -----------------------------------------------------------------
        // Scenario 3: find() returns a non‑null KeyMap whose hasRootValue() is false
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> resultFalse = Mockito.mock(KeyMap.class);
        Mockito.when(resultFalse.hasRootValue()).thenReturn(false);
        Mockito.doReturn(resultFalse).when(spyMap).find(Mockito.<Iterator<String>>any());

        assertFalse("hasRootValue should be false when the found sub‑map reports no root value",
                spyMap.hasRootValue(Arrays.asList("another", "path")));
    }
}
