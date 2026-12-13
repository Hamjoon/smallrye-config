package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#hasRootValue(NameIterator)}.
 */
public class KeyMap_hasRootValue_27_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a spy of a real KeyMap – we will stub the find(NameIterator) method.
        @SuppressWarnings("unchecked")
        KeyMap<String> keyMap = Mockito.spy(new KeyMap<>());

        // Mock a NameIterator – its internal behaviour is irrelevant because we stub find().
        NameIterator nameIter = Mockito.mock(NameIterator.class);

        // -----------------------------------------------------------------
        // Scenario 1: find() returns a non‑null KeyMap whose hasRootValue() is true.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> foundTrue = Mockito.mock(KeyMap.class);
        Mockito.when(foundTrue.hasRootValue()).thenReturn(true);
        Mockito.doReturn(foundTrue).when(keyMap).find(nameIter);

        assertTrue("hasRootValue should be true when the found node reports a root value",
                keyMap.hasRootValue(nameIter));

        // -----------------------------------------------------------------
        // Scenario 2: find() returns null – the method must return false.
        // -----------------------------------------------------------------
        Mockito.doReturn(null).when(keyMap).find(nameIter);

        assertFalse("hasRootValue should be false when find() returns null",
                keyMap.hasRootValue(nameIter));

        // -----------------------------------------------------------------
        // Scenario 3: find() returns a non‑null KeyMap whose hasRootValue() is false.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> foundFalse = Mockito.mock(KeyMap.class);
        Mockito.when(foundFalse.hasRootValue()).thenReturn(false);
        Mockito.doReturn(foundFalse).when(keyMap).find(nameIter);

        assertFalse("hasRootValue should be false when the found node reports no root value",
                keyMap.hasRootValue(nameIter));
    }
}
