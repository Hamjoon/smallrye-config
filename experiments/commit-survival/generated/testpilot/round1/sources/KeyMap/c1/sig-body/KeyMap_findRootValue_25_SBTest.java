package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.KeyMap.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findRootValue(NameIterator)}.
 */
public class KeyMap_findRootValue_25_SBTest {

    @Test
    public void testFindRootValue() {
        // Mock a NameIterator – its behaviour is irrelevant for this test because we stub the find() call.
        NameIterator mockNi = Mockito.mock(NameIterator.class);

        // Create a child KeyMap that will be returned by the stubbed find() method.
        @SuppressWarnings("unchecked")
        KeyMap<String> childMap = Mockito.mock(KeyMap.class);
        Mockito.when(childMap.getRootValue()).thenReturn("expectedRoot");

        // Create a KeyMap spy that calls the real findRootValue() implementation.
        @SuppressWarnings("unchecked")
        KeyMap<String> keyMap = Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // Scenario 1: find() returns a non‑null child map – the root value should be returned.
        // -----------------------------------------------------------------
        Mockito.doReturn(childMap)
               .when(keyMap)
               .find(Mockito.eq(mockNi), Mockito.any(StringBuilder.class));

        String result = keyMap.findRootValue(mockNi);
        assertEquals("expectedRoot", result);

        // -----------------------------------------------------------------
        // Scenario 2: find() returns null – findRootValue() should return null.
        // -----------------------------------------------------------------
        Mockito.doReturn(null)
               .when(keyMap)
               .find(Mockito.eq(mockNi), Mockito.any(StringBuilder.class));

        assertNull(keyMap.findRootValue(mockNi));
    }
}
