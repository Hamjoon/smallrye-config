package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#find(NameIterator, StringBuilder)}.
 *
 * The test verifies that an empty {@code KeyMap} returns {@code null}
 * for any {@link NameIterator} (including an iterator that reports no
 * remaining elements). This is the most basic contract of the method
 * and works regardless of the internal implementation details of
 * {@code KeyMap}.
 */
public class KeyMap_find_14_STest {

    @Test
    public void testFind() {
        // Create an empty KeyMap instance (no entries have been added)
        KeyMap<String> map = new KeyMap<>();

        // Mock a NameIterator that pretends there are no more name parts.
        // The exact methods used by KeyMap#find are not public, but we
        // know it at least checks hasNext() before attempting to read a part.
        NameIterator iterator = Mockito.mock(NameIterator.class);
        Mockito.when(iterator.hasNext()).thenReturn(false);

        // Prepare a StringBuilder that the method may use to accumulate the
        // traversed key parts. Its initial content is irrelevant for this test.
        StringBuilder sb = new StringBuilder();

        // Invoke the method under test.
        KeyMap<String> result = map.find(iterator, sb);

        // Since the map is empty, the expected result is null.
        assertNull("find should return null for an empty KeyMap", result);
    }
}
