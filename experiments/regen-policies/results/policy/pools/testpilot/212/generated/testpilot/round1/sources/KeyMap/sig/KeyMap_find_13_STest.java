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

        // Populate the map with a simple key/value pair
        map.put("my.key", "myValue");

        // Mock a NameIterator that iterates over the parts of the key "my.key"
        NameIterator iterator = Mockito.mock(NameIterator.class);
        // Simulate three calls: "my", "key", then end of iteration
        Mockito.when(iterator.hasNext()).thenReturn(true, true, false);
        Mockito.when(iterator.next()).thenReturn("my", "key");

        // The find method should locate the value associated with the key
        assertEquals("myValue", map.find(iterator));
    }
}
