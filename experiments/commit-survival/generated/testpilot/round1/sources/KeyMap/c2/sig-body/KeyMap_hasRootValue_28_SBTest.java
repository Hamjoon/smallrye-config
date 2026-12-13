package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 */
public class KeyMap_hasRootValue_28_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a spy of a concrete KeyMap instance (the generic type is irrelevant for the test)
        KeyMap<String> map = Mockito.spy(new KeyMap<>());

        // --------------------------------------------------------------------
        // 1️⃣  Result is non‑null and its hasRootValue() returns true → should be true
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> foundTrue = (KeyMap<String>) Mockito.mock(KeyMap.class);
        Mockito.when(foundTrue.hasRootValue()).thenReturn(true);
        // stub the protected find(Iterator) method on the spy
        Mockito.doReturn(foundTrue).when(map).find(Mockito.<Iterator<String>>any());

        assertTrue("When find() returns a non‑null KeyMap whose hasRootValue() is true, "
                + "hasRootValue(Iterable) must return true",
                map.hasRootValue(Arrays.asList("some", "key")));

        // --------------------------------------------------------------------
        // 2️⃣  Result is non‑null but its hasRootValue() returns false → should be false
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> foundFalse = (KeyMap<String>) Mockito.mock(KeyMap.class);
        Mockito.when(foundFalse.hasRootValue()).thenReturn(false);
        Mockito.doReturn(foundFalse).when(map).find(Mockito.<Iterator<String>>any());

        assertFalse("When find() returns a non‑null KeyMap whose hasRootValue() is false, "
                + "hasRootValue(Iterable) must return false",
                map.hasRootValue(Collections.singletonList("another")));

        // --------------------------------------------------------------------
        // 3️⃣  Result is null → should be false
        // --------------------------------------------------------------------
        Mockito.doReturn(null).when(map).find(Mockito.<Iterator<String>>any());

        assertFalse("When find() returns null, hasRootValue(Iterable) must return false",
                map.hasRootValue(Collections.emptyList()));
    }
}
