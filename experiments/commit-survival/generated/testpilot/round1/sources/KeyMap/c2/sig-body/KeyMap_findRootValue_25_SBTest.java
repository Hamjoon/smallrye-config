package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findRootValue(NameIterator)}.
 */
public class KeyMap_findRootValue_25_SBTest {

    @Test
    public void testFindRootValue() {
        // Mock a NameIterator – its behaviour is irrelevant for this test
        NameIterator ni = Mockito.mock(NameIterator.class);

        // Create a spy (real‑method call) of a generic KeyMap instance
        @SuppressWarnings("unchecked")
        KeyMap<String> keyMap = (KeyMap<String>) Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // Scenario 1: the internal find() returns null → findRootValue should return null
        // -----------------------------------------------------------------
        Mockito.doReturn(null)
               .when(keyMap)
               .find(Mockito.eq(ni), Mockito.any(StringBuilder.class));

        assertNull("When find() returns null, findRootValue must return null", keyMap.findRootValue(ni));

        // -----------------------------------------------------------------
        // Scenario 2: the internal find() returns a KeyMap whose getRootValue()
        //               returns a non‑null value → findRootValue should return that value
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> resultMap = (KeyMap<String>) Mockito.mock(KeyMap.class);
        Mockito.when(resultMap.getRootValue()).thenReturn("rootValue");

        Mockito.doReturn(resultMap)
               .when(keyMap)
               .find(Mockito.eq(ni), Mockito.any(StringBuilder.class));

        assertEquals("rootValue", keyMap.findRootValue(ni));
    }
}
