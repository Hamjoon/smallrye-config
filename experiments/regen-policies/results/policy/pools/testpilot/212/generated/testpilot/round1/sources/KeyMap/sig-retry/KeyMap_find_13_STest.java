package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#find(NameIterator)}.
 */
public class KeyMap_find_13_STest {

    @Test
    public void testFind() {
        // Create an empty KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // Mock a NameIterator that reports no elements (hasNext() == false)
        NameIterator emptyIterator = Mockito.mock(NameIterator.class);
        Mockito.when(emptyIterator.hasNext()).thenReturn(false);

        // When the map is empty, find should return null for any iterator
        assertNull("find() should return null when the map is empty and the iterator has no elements",
                map.find(emptyIterator));

        // Populate the map with a simple key/value pair.
        // The generic put method of KeyMap expects a sub‑map, so we create a leaf node,
        // set its value and then insert that leaf into the parent map.
        KeyMap<String> leaf = new KeyMap<>();
        leaf.setValue("myValue");          // store the actual value in the leaf node
        map.put("my.key", leaf);           // associate the leaf with the hierarchical key

        // Use a real NameIterator implementation for the key "my.key"
        NameIterator iterator = new NameIterator() {
            private final String[] parts = "my.key".split("\\.");
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < parts.length;
            }

            @Override
            public String next() {
                return parts[index++];
            }
        };

        // The find method should locate the value associated with the key
        assertEquals("myValue", map.find(iterator));
    }
}
