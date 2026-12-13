package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#hasRootValue(NameIterator)}.
 */
public class KeyMap_hasRootValue_27_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a spy of a concrete KeyMap instance so we can stub the protected find method.
        @SuppressWarnings("unchecked")
        KeyMap<Object> spyMap = Mockito.spy(new KeyMap<>());

        // Mock NameIterator instances for the different scenarios.
        NameIterator niWithValue = Mockito.mock(NameIterator.class);
        NameIterator niWithoutValue = Mockito.mock(NameIterator.class);
        NameIterator niNotFound = Mockito.mock(NameIterator.class);

        // Mock a KeyMap that reports having a root value.
        @SuppressWarnings("unchecked")
        KeyMap<Object> mapWithRoot = Mockito.mock(KeyMap.class);
        Mockito.when(mapWithRoot.hasRootValue()).thenReturn(true);

        // Mock a KeyMap that reports NOT having a root value.
        @SuppressWarnings("unchecked")
        KeyMap<Object> mapWithoutRoot = Mockito.mock(KeyMap.class);
        Mockito.when(mapWithoutRoot.hasRootValue()).thenReturn(false);

        // Stub the spy's find method for each NameIterator.
        Mockito.doReturn(mapWithRoot).when(spyMap).find(niWithValue);
        Mockito.doReturn(mapWithoutRoot).when(spyMap).find(niWithoutValue);
        Mockito.doReturn(null).when(spyMap).find(niNotFound);

        // 1. When find returns a map that has a root value → true.
        assertTrue("Expected true when the underlying map has a root value", spyMap.hasRootValue(niWithValue));

        // 2. When find returns a map that does NOT have a root value → false.
        assertFalse("Expected false when the underlying map has no root value", spyMap.hasRootValue(niWithoutValue));

        // 3. When find returns null → false.
        assertFalse("Expected false when the underlying map cannot be found (null)", spyMap.hasRootValue(niNotFound));
    }
}
