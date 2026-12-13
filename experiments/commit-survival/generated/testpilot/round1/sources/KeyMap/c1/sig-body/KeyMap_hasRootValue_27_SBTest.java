package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.KeyMap.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#hasRootValue(NameIterator)}.
 *
 * The test uses a spy on {@link KeyMap} and a mock {@link NameIterator}
 * to control the result of the internal {@code find(NameIterator)} call.
 * By stubbing the {@code find} method we can verify that {@code hasRootValue}
 * correctly forwards the call to the returned {@link KeyMap} and returns
 * the appropriate boolean value.
 */
public class KeyMap_hasRootValue_27_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a spy of a concrete KeyMap instance (generic type is irrelevant for the test)
        @SuppressWarnings("unchecked")
        KeyMap<String> keyMapSpy = Mockito.spy(new KeyMap<>());

        // Mock the NameIterator that will be passed to hasRootValue
        NameIterator mockIterator = Mockito.mock(NameIterator.class);

        // Mock the KeyMap that find(NameIterator) is supposed to return
        @SuppressWarnings("unchecked")
        KeyMap<String> foundMap = Mockito.mock(KeyMap.class);

        // Stub the internal find method to return our mocked map
        Mockito.when(keyMapSpy.find(mockIterator)).thenReturn(foundMap);

        // ---- Scenario 1: the found map reports a root value ----
        Mockito.when(foundMap.hasRootValue()).thenReturn(true);
        assertTrue("hasRootValue should return true when the found map has a root value",
                keyMapSpy.hasRootValue(mockIterator));

        // ---- Scenario 2: the found map reports no root value ----
        Mockito.when(foundMap.hasRootValue()).thenReturn(false);
        assertFalse("hasRootValue should return false when the found map has no root value",
                keyMapSpy.hasRootValue(mockIterator));

        // ---- Scenario 3: find returns null (no matching map) ----
        Mockito.when(keyMapSpy.find(mockIterator)).thenReturn(null);
        assertFalse("hasRootValue should return false when find(NameIterator) returns null",
                keyMapSpy.hasRootValue(mockIterator));
    }
}
