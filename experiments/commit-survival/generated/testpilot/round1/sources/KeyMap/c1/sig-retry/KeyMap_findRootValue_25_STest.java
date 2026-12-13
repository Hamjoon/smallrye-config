package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findRootValue(NameIterator)}.
 */
public class KeyMap_findRootValue_25_STest {

    @Test
    public void testFindRootValue() {
        // Prepare a KeyMap with a single entry that has a root value
        KeyMap<String> map = new KeyMap<>();

        // The leaf node for the key "existing"
        KeyMap<String> leaf = new KeyMap<>();
        leaf.setRootValue("rootValue");   // store the value in the leaf node
        map.put("existing", leaf);        // attach the leaf to the root map

        // -------------------------------------------------
        // 1) The iterator points to a key that exists → value is returned
        // -------------------------------------------------
        NameIterator existingIter = Mockito.mock(NameIterator.class);
        Mockito.when(existingIter.getName()).thenReturn("existing");
        // findRootValue only cares about the current name; the rest of the iterator is irrelevant
        Mockito.when(existingIter.hasNext()).thenReturn(false);

        String found = map.findRootValue(existingIter);
        assertEquals("rootValue", found);

        // -------------------------------------------------
        // 2) The iterator points to a key that does NOT exist → null is returned
        // -------------------------------------------------
        NameIterator missingIter = Mockito.mock(NameIterator.class);
        Mockito.when(missingIter.getName()).thenReturn("missing");
        Mockito.when(missingIter.hasNext()).thenReturn(false);

        assertNull(map.findRootValue(missingIter));
    }
}
