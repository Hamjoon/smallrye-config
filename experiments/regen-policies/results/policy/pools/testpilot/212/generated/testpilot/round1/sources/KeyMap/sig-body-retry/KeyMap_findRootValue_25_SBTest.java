package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

/**
 * Tests for {@link KeyMap#findRootValue(NameIterator)}.
 */
public class KeyMap_findRootValue_25_SBTest {

    @Test
    public void testFindRootValue() {
        // a dummy NameIterator – the overridden {@code find} does not use it
        NameIterator dummyIterator = Mockito.mock(NameIterator.class);

        // --------------------------------------------------------------------
        // Scenario 1 – the internal {@code find} method returns a non‑null
        // KeyMap whose {@code getRootValue()} returns a known value.
        // --------------------------------------------------------------------
        // mock the outer KeyMap
        @SuppressWarnings("unchecked")
        KeyMap<String> mapReturningRoot = Mockito.mock(KeyMap.class);
        // mock the inner KeyMap that will be returned by the protected {@code find}
        @SuppressWarnings("unchecked")
        KeyMap<String> innerMap = Mockito.mock(KeyMap.class);
        Mockito.when(innerMap.getRootValue()).thenReturn("expectedRoot");
        // stub the protected {@code find} method
        Mockito.doReturn(innerMap)
               .when(mapReturningRoot)
               .find(ArgumentMatchers.any(NameIterator.class), ArgumentMatchers.any(StringBuilder.class));

        assertEquals("expectedRoot", mapReturningRoot.findRootValue(dummyIterator));

        // --------------------------------------------------------------------
        // Scenario 2 – the internal {@code find} method returns {@code null},
        // which should cause {@code findRootValue} to return {@code null}.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> mapReturningNull = Mockito.mock(KeyMap.class);
        Mockito.doReturn(null)
               .when(mapReturningNull)
               .find(ArgumentMatchers.any(NameIterator.class), ArgumentMatchers.any(StringBuilder.class));

        assertNull(mapReturningNull.findRootValue(dummyIterator));
    }
}
