package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class KeyMap_hasRootValue_27_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a spy of an empty KeyMap so we can stub the protected find method
        KeyMap<String> map = Mockito.spy(new KeyMap<>());

        // Mock a NameIterator – its actual behaviour is irrelevant because we stub find()
        NameIterator nameIter = mock(NameIterator.class);

        // --------- Scenario 1: find() returns a sub‑map whose hasRootValue() is true ----------
        @SuppressWarnings("unchecked")
        KeyMap<String> subMapTrue = (KeyMap<String>) mock(KeyMap.class);
        when(subMapTrue.hasRootValue()).thenReturn(true);
        // Stub the protected find method to return the sub‑map
        doReturn(subMapTrue).when(map).find(nameIter);
        // The method under test should return true
        assertTrue("hasRootValue should be true when sub‑map reports a root value", map.hasRootValue(nameIter));

        // --------- Scenario 2: find() returns a sub‑map whose hasRootValue() is false ----------
        @SuppressWarnings("unchecked")
        KeyMap<String> subMapFalse = (KeyMap<String>) mock(KeyMap.class);
        when(subMapFalse.hasRootValue()).thenReturn(false);
        doReturn(subMapFalse).when(map).find(nameIter);
        // The method under test should return false
        assertFalse("hasRootValue should be false when sub‑map reports no root value", map.hasRootValue(nameIter));

        // --------- Scenario 3: find() returns null (no matching sub‑map) ----------
        doReturn(null).when(map).find(nameIter);
        // The method under test should return false
        assertFalse("hasRootValue should be false when find() returns null", map.hasRootValue(nameIter));
    }
}
